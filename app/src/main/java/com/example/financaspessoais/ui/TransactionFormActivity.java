package com.example.financaspessoais.ui;

import android.app.DatePickerDialog;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.financaspessoais.R;
import com.example.financaspessoais.data.CategoryDao;
import com.example.financaspessoais.data.TransactionDao;
import com.example.financaspessoais.model.Category;
import com.example.financaspessoais.model.Transaction;
import com.example.financaspessoais.util.Formatters;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Formulário de cadastro e edição de transações, com validação de todos os campos.
 * Se receber EXTRA_ID, abre em modo edição (com opção de excluir).
 */
public class TransactionFormActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "extra_transaction_id";
    private static final String TAG = "TransactionForm";
    private static final long MAX_CENTS = 100_000_000_00L; // R$ 100 milhões

    private TransactionDao transactionDao;
    private CategoryDao categoryDao;

    private long editingId = 0;
    private int selectedType = Transaction.TIPO_DESPESA;
    private Category selectedCategory;
    private String selectedDateIso;
    private List<Category> categories = new ArrayList<>();

    private MaterialButtonToggleGroup toggleType;
    private TextInputLayout tilDescription, tilAmount, tilCategory, tilDate;
    private TextInputEditText etDescription, etAmount, etDate, etNote;
    private MaterialAutoCompleteTextView actCategory;
    private MaterialButton btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_form);

        transactionDao = new TransactionDao(this);
        categoryDao = new CategoryDao(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        bindViews();
        setupListeners();

        editingId = getIntent().getLongExtra(EXTRA_ID, 0);
        if (editingId > 0) {
            setTitle(R.string.edit_transaction);
            loadTransaction();
        } else {
            setTitle(R.string.new_transaction);
            selectedDateIso = Formatters.todayIso();
            etDate.setText(Formatters.isoToBr(selectedDateIso));
            toggleType.check(R.id.btn_expense);
            loadCategories();
        }
        updateTypeColors();
    }

    private void bindViews() {
        toggleType = findViewById(R.id.toggle_type);
        tilDescription = findViewById(R.id.til_description);
        tilAmount = findViewById(R.id.til_amount);
        tilCategory = findViewById(R.id.til_category);
        tilDate = findViewById(R.id.til_date);
        etDescription = findViewById(R.id.et_description);
        etAmount = findViewById(R.id.et_amount);
        etDate = findViewById(R.id.et_date);
        etNote = findViewById(R.id.et_note);
        actCategory = findViewById(R.id.act_category);
        btnSave = findViewById(R.id.btn_save);
    }

    private void setupListeners() {
        toggleType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            int newType = checkedId == R.id.btn_income ? Transaction.TIPO_RECEITA : Transaction.TIPO_DESPESA;
            if (newType != selectedType) {
                selectedType = newType;
                selectedCategory = null; // categorias de receita e despesa são diferentes
                actCategory.setText("", false);
                loadCategories();
                updateTypeColors();
            }
        });

        actCategory.setOnItemClickListener((parent, view, position, id) -> {
            selectedCategory = (Category) parent.getItemAtPosition(position);
            tilCategory.setError(null);
        });

        etDate.setOnClickListener(v -> showDatePicker());
        tilDate.setEndIconOnClickListener(v -> showDatePicker());

        btnSave.setOnClickListener(v -> save());

        MaterialButton btnDelete = findViewById(R.id.btn_delete);
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadCategories() {
        try {
            categories = categoryDao.getByType(selectedType);
            ArrayAdapter<Category> adapter = new ArrayAdapter<>(this, R.layout.item_dropdown, categories);
            actCategory.setAdapter(adapter);
        } catch (Exception e) {
            Log.e(TAG, "Erro ao carregar categorias", e);
            Toast.makeText(this, R.string.error_load, Toast.LENGTH_LONG).show();
        }
    }

    private void loadTransaction() {
        Transaction t;
        try {
            t = transactionDao.getById(editingId);
        } catch (Exception e) {
            Log.e(TAG, "Erro ao carregar transação", e);
            t = null;
        }
        if (t == null) {
            Toast.makeText(this, R.string.error_not_found, Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        selectedType = t.getType();
        toggleType.check(t.isIncome() ? R.id.btn_income : R.id.btn_expense);
        loadCategories();

        selectedCategory = categoryDao.getById(t.getCategoryId());
        if (selectedCategory != null) {
            actCategory.setText(selectedCategory.getName(), false);
        }

        etDescription.setText(t.getDescription());
        etAmount.setText(Formatters.centsToInput(t.getAmountCents()));
        selectedDateIso = t.getDate();
        etDate.setText(Formatters.isoToBr(selectedDateIso));
        etNote.setText(t.getNote());

        findViewById(R.id.btn_delete).setVisibility(View.VISIBLE);
    }

    /** Muda a cor do botão Salvar conforme o tipo (verde = receita, vermelho = despesa). */
    private void updateTypeColors() {
        int color = ContextCompat.getColor(this,
                selectedType == Transaction.TIPO_RECEITA ? R.color.income : R.color.expense);
        btnSave.setBackgroundTintList(ColorStateList.valueOf(color));
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        if (selectedDateIso != null && selectedDateIso.length() >= 10) {
            cal.set(Integer.parseInt(selectedDateIso.substring(0, 4)),
                    Integer.parseInt(selectedDateIso.substring(5, 7)) - 1,
                    Integer.parseInt(selectedDateIso.substring(8, 10)));
        }
        new DatePickerDialog(this, (view, year, monthOfYear, dayOfMonth) -> {
            selectedDateIso = Formatters.toIso(year, monthOfYear, dayOfMonth);
            etDate.setText(Formatters.isoToBr(selectedDateIso));
            tilDate.setError(null);
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    /** Valida os campos e grava no banco (INSERT ou UPDATE). */
    private void save() {
        tilDescription.setError(null);
        tilAmount.setError(null);
        tilCategory.setError(null);
        tilDate.setError(null);

        String description = text(etDescription);
        long cents = Formatters.parseCents(text(etAmount));
        boolean valid = true;

        if (description.isEmpty()) {
            tilDescription.setError(getString(R.string.error_required));
            valid = false;
        } else if (description.length() < 2) {
            tilDescription.setError(getString(R.string.error_description_short));
            valid = false;
        }

        if (text(etAmount).isEmpty()) {
            tilAmount.setError(getString(R.string.error_required));
            valid = false;
        } else if (cents < 0) {
            tilAmount.setError(getString(R.string.error_amount_invalid));
            valid = false;
        } else if (cents == 0) {
            tilAmount.setError(getString(R.string.error_amount_zero));
            valid = false;
        } else if (cents > MAX_CENTS) {
            tilAmount.setError(getString(R.string.error_amount_too_big));
            valid = false;
        }

        if (selectedCategory == null) {
            tilCategory.setError(getString(R.string.error_category));
            valid = false;
        }

        if (selectedDateIso == null) {
            tilDate.setError(getString(R.string.error_required));
            valid = false;
        }

        if (!valid) {
            Toast.makeText(this, R.string.error_fix_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        Transaction t = new Transaction();
        t.setDescription(description);
        t.setAmountCents(cents);
        t.setType(selectedType);
        t.setCategoryId(selectedCategory.getId());
        t.setDate(selectedDateIso);
        String note = text(etNote);
        t.setNote(note.isEmpty() ? null : note);

        try {
            if (editingId > 0) {
                t.setId(editingId);
                transactionDao.update(t);
                Toast.makeText(this, R.string.transaction_updated, Toast.LENGTH_SHORT).show();
            } else {
                transactionDao.insert(t);
                Toast.makeText(this, R.string.transaction_saved, Toast.LENGTH_SHORT).show();
            }
            finish();
        } catch (Exception e) {
            Log.e(TAG, "Erro ao salvar", e);
            Toast.makeText(this, R.string.error_save, Toast.LENGTH_LONG).show();
        }
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_transaction_title)
                .setMessage(getString(R.string.delete_transaction_message, text(etDescription)))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    try {
                        transactionDao.delete(editingId);
                        Toast.makeText(this, R.string.transaction_deleted, Toast.LENGTH_SHORT).show();
                        finish();
                    } catch (Exception e) {
                        Log.e(TAG, "Erro ao excluir", e);
                        Toast.makeText(this, R.string.error_delete, Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    private static String text(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
