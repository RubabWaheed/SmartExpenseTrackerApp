package com.student.smartexpense.ui;

import android.app.DatePickerDialog;
import android.content.ActivityNotFoundException;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.content.FileProvider;
import androidx.exifinterface.media.ExifInterface;

import com.student.smartexpense.R;
import com.student.smartexpense.data.Expense;
import com.student.smartexpense.data.ExpenseDbHelper;
import com.student.smartexpense.logic.CategorySuggester;
import com.student.smartexpense.logic.Money;
import com.student.smartexpense.util.Notifier;
import com.student.smartexpense.util.Prefs;

import java.io.File;
import java.io.IOException;
import java.text.DateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;

/** Form for adding or editing an expense, with an optional receipt photo. */
public class AddExpenseActivity extends BaseActivity {
    public static final String EXTRA_ID = "expense_id";

    private ExpenseDbHelper db;
    private Prefs prefs;
    private Expense expense = new Expense();

    private EditText title;
    private EditText amount;
    private EditText note;
    private Spinner category;
    private Button dateButton;
    private ImageView preview;

    private long date = System.currentTimeMillis();
    private String savedReceipt;   // photo already in the database
    private String receipt;        // photo currently shown
    private String pendingPhoto;   // file the camera is writing to
    private boolean categoryChosen;
    private boolean saved;

    private final ActivityResultLauncher<Uri> takePicture =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (pendingPhoto == null) return;
                if (success) {
                    discardUnsaved();
                    receipt = pendingPhoto;
                    showReceipt();
                } else {
                    new File(pendingPhoto).delete();
                }
                pendingPhoto = null;
            });

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_add_expense);
        showBackArrow();
        db = new ExpenseDbHelper(this);
        prefs = new Prefs(this);

        title = findViewById(R.id.inputTitle);
        amount = findViewById(R.id.inputAmount);
        note = findViewById(R.id.inputNote);
        category = findViewById(R.id.spinnerCategory);
        dateButton = findViewById(R.id.buttonDate);
        preview = findViewById(R.id.imageReceipt);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, CategorySuggester.CATEGORIES);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        category.setAdapter(adapter);
        category.setSelection(CategorySuggester.CATEGORIES.length - 1);

        long id = getIntent().getLongExtra(EXTRA_ID, 0);
        if (id != 0) {
            Expense found = db.find(prefs.userId(), id);
            if (found == null) {
                finish();
                return;
            }
            expense = found;
            savedReceipt = found.receiptPath;
            receipt = found.receiptPath;
            date = found.date;
            categoryChosen = true; // never overwrite a saved category
            setTitle("Edit expense");
            if (state == null) {
                title.setText(found.title);
                amount.setText(Money.plain(found.amountMinor));
                note.setText(found.note);
                category.setSelection(Math.max(0,
                        Arrays.asList(CategorySuggester.CATEGORIES).indexOf(found.category)));
            }
        }
        if (state != null) {
            date = state.getLong("date", date);
            receipt = state.getString("receipt");
            pendingPhoto = state.getString("pending");
            categoryChosen = state.getBoolean("chosen");
        }

        category.setOnTouchListener((v, event) -> {
            categoryChosen = true; // the user's choice wins over suggestions
            return false;
        });
        title.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                String guess = CategorySuggester.suggest(s.toString());
                if (!categoryChosen && guess != null) {
                    category.setSelection(
                            Arrays.asList(CategorySuggester.CATEGORIES).indexOf(guess));
                }
            }
        });

        dateButton.setOnClickListener(v -> pickDate());
        findViewById(R.id.buttonCamera).setOnClickListener(v -> openCamera());
        findViewById(R.id.buttonSave).setOnClickListener(v -> save());
        showDate();
        showReceipt();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putLong("date", date);
        out.putString("receipt", receipt);
        out.putString("pending", pendingPhoto);
        out.putBoolean("chosen", categoryChosen);
    }

    @Override
    protected void onDestroy() {
        if (isFinishing() && !saved) discardUnsaved();
        db.close();
        super.onDestroy();
    }

    private void discardUnsaved() {
        if (receipt != null && !receipt.equals(savedReceipt)) new File(receipt).delete();
    }

    private void pickDate() {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(date);
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            c.set(year, month, day);
            date = c.getTimeInMillis();
            showDate();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void showDate() {
        dateButton.setText("Date: "
                + DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(date)));
    }

    private void openCamera() {
        File folder = new File(getFilesDir(), "receipts");
        if (!folder.exists() && !folder.mkdirs()) {
            Toast.makeText(this, "Cannot create receipts folder", Toast.LENGTH_SHORT).show();
            return;
        }
        File photo = new File(folder, "receipt_" + System.currentTimeMillis() + ".jpg");
        pendingPhoto = photo.getAbsolutePath();
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".files", photo);
        try {
            takePicture.launch(uri);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
        }
    }

    /** Loads a scaled-down copy and applies the camera's rotation tag. */
    private void showReceipt() {
        if (receipt == null || !new File(receipt).exists()) {
            preview.setVisibility(View.GONE);
            return;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = 4;
        Bitmap bitmap = BitmapFactory.decodeFile(receipt, options);
        if (bitmap == null) return;
        try {
            int degrees = new ExifInterface(receipt).getRotationDegrees();
            if (degrees != 0) {
                Matrix matrix = new Matrix();
                matrix.postRotate(degrees);
                bitmap = Bitmap.createBitmap(bitmap, 0, 0,
                        bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            }
        } catch (IOException ignored) {
            // show the photo unrotated
        }
        preview.setImageBitmap(bitmap);
        preview.setVisibility(View.VISIBLE);
    }

    private void save() {
        String name = title.getText().toString().trim();
        long minor = Money.parse(amount.getText().toString());
        if (name.isEmpty()) {
            title.setError("Title is required");
            return;
        }
        if (minor < 0) {
            amount.setError("Enter an amount greater than 0");
            return;
        }
        expense.title = name;
        expense.amountMinor = minor;
        expense.category = (String) category.getSelectedItem();
        expense.date = date;
        expense.note = note.getText().toString().trim();
        expense.receiptPath = receipt;
        db.save(prefs.userId(), expense);
        if (savedReceipt != null && !savedReceipt.equals(receipt)) new File(savedReceipt).delete();
        saved = true;
        Notifier.checkBudget(this);
        finish();
    }
}
