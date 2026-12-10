package com.example.financaspessoais.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.financaspessoais.R;
import com.example.financaspessoais.data.SampleDataGenerator;
import com.example.financaspessoais.data.TransactionDao;
import com.example.financaspessoais.model.Transaction;
import com.example.financaspessoais.ui.adapters.TransactionAdapter;
import com.example.financaspessoais.util.Formatters;
import com.example.financaspessoais.util.MonthRef;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;

/**
 * Tela principal: resumo do mês (saldo, receitas, despesas), filtros, busca
 * e lista de transações. A partir dela o usuário navega para as demais telas.
 */
public class MainActivity extends AppCompatActivity implements TransactionAdapter.Listener {

    private static final String TAG = "MainActivity";
    private static final String STATE_YEAR = "state_year";
    private static final String STATE_MONTH = "state_month";

    private TransactionDao transactionDao;
    private TransactionAdapter adapter;

    private MonthRef month;
    private int typeFilter = 0; // 0 = todas
    private String searchQuery = "";

    private View root;
    private TextView tvMonth;
    private TextView tvBalance;
    private TextView tvIncome;
    private TextView tvExpense;
    private TextView tvAccumulated;
    private TextView tvEmpty;
    private ExtendedFloatingActionButton fab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        transactionDao = new TransactionDao(this);
        month = savedInstanceState != null
                ? new MonthRef(savedInstanceState.getInt(STATE_YEAR), savedInstanceState.getInt(STATE_MONTH))
                : MonthRef.current();

        root = findViewById(R.id.root);
        tvMonth = findViewById(R.id.tv_month);
        tvBalance = findViewById(R.id.tv_balance);
        tvIncome = findViewById(R.id.tv_income);
        tvExpense = findViewById(R.id.tv_expense);
        tvAccumulated = findViewById(R.id.tv_accumulated);
        tvEmpty = findViewById(R.id.tv_empty);
        fab = findViewById(R.id.fab_add);

        setupMonthSelector();
        setupList();
        setupFilters();

        fab.setOnClickListener(v -> startActivity(new Intent(this, TransactionFormActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // recarrega ao voltar do formulário
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_YEAR, month.year);
        outState.putInt(STATE_MONTH, month.month);
    }

    private void setupMonthSelector() {
        ImageButton btnPrev = findViewById(R.id.btn_prev_month);
        ImageButton btnNext = findViewById(R.id.btn_next_month);
        btnPrev.setOnClickListener(v -> {
            month = month.previous();
            loadData();
        });
        btnNext.setOnClickListener(v -> {
            month = month.next();
            loadData();
        });
        // tocar no nome do mês volta para o mês atual
        tvMonth.setOnClickListener(v -> {
            month = MonthRef.current();
            loadData();
        });
    }

    private void setupList() {
        RecyclerView recycler = findViewById(R.id.recycler_transactions);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adapter = new TransactionAdapter(this);
        recycler.setAdapter(adapter);

        // recolhe o botão "Nova transação" ao rolar a lista
        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                if (dy > 0) fab.shrink();
                else if (dy < 0) fab.extend();
            }
        });
    }

    private void setupFilters() {
        ChipGroup chipGroup = findViewById(R.id.chip_group_filter);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip_income) {
                typeFilter = Transaction.TIPO_RECEITA;
            } else if (id == R.id.chip_expense) {
                typeFilter = Transaction.TIPO_DESPESA;
            } else {
                typeFilter = 0;
            }
            loadData();
        });
    }

    /** Busca os dados no banco e atualiza o resumo e a lista. */
    private void loadData() {
        tvMonth.setText(month.label());
        try {
            long[] totals = transactionDao.getTotals(month);
            long income = totals[0];
            long expense = totals[1];

            tvIncome.setText(Formatters.money(income));
            tvExpense.setText(Formatters.money(expense));
            tvBalance.setText(Formatters.money(income - expense));
            tvAccumulated.setText(getString(R.string.accumulated_balance,
                    Formatters.money(transactionDao.getAccumulatedBalance(month))));

            List<Transaction> list = transactionDao.list(month, typeFilter, searchQuery);
            adapter.setItems(list);
            tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            tvEmpty.setText(searchQuery.isEmpty() ? R.string.empty_transactions : R.string.empty_search);
        } catch (Exception e) {
            Log.e(TAG, "Erro ao carregar dados", e);
            Toast.makeText(this, R.string.error_load, Toast.LENGTH_LONG).show();
        }
    }

    // ---------------- Lista ----------------

    @Override
    public void onTransactionClick(Transaction transaction) {
        Intent intent = new Intent(this, TransactionFormActivity.class);
        intent.putExtra(TransactionFormActivity.EXTRA_ID, transaction.getId());
        startActivity(intent);
    }

    @Override
    public void onTransactionLongClick(Transaction transaction) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_transaction_title)
                .setMessage(getString(R.string.delete_transaction_message, transaction.getDescription()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> deleteWithUndo(transaction))
                .show();
    }

    private void deleteWithUndo(Transaction transaction) {
        try {
            transactionDao.delete(transaction.getId());
            loadData();
            Snackbar.make(root, R.string.transaction_deleted, Snackbar.LENGTH_LONG)
                    .setAnchorView(fab)
                    .setAction(R.string.undo, v -> {
                        transactionDao.insert(transaction); // reinsere com os mesmos dados
                        loadData();
                    })
                    .show();
        } catch (Exception e) {
            Log.e(TAG, "Erro ao excluir", e);
            Toast.makeText(this, R.string.error_delete, Toast.LENGTH_LONG).show();
        }
    }

    // ---------------- Menu ----------------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        if (searchView != null) {
            searchView.setQueryHint(getString(R.string.search_hint));
            searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                @Override
                public boolean onQueryTextSubmit(String query) {
                    searchView.clearFocus();
                    return true;
                }

                @Override
                public boolean onQueryTextChange(String newText) {
                    searchQuery = newText == null ? "" : newText.trim();
                    loadData();
                    return true;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_reports) {
            Intent intent = new Intent(this, ReportActivity.class);
            intent.putExtra(ReportActivity.EXTRA_YEAR, month.year);
            intent.putExtra(ReportActivity.EXTRA_MONTH, month.month);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_categories) {
            startActivity(new Intent(this, CategoriesActivity.class));
            return true;
        } else if (id == R.id.action_quotes) {
            startActivity(new Intent(this, QuotesActivity.class));
            return true;
        } else if (id == R.id.action_sample) {
            confirmSampleData();
            return true;
        } else if (id == R.id.action_clear) {
            confirmClearAll();
            return true;
        } else if (id == R.id.action_about) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.app_name)
                    .setMessage(R.string.about_message)
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmSampleData() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.sample_title)
                .setMessage(R.string.sample_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.generate, (d, w) -> {
                    try {
                        int count = SampleDataGenerator.generate(this);
                        month = MonthRef.current();
                        loadData();
                        Snackbar.make(root, getString(R.string.sample_generated, count), Snackbar.LENGTH_LONG)
                                .setAnchorView(fab).show();
                    } catch (Exception e) {
                        Log.e(TAG, "Erro ao gerar dados", e);
                        Toast.makeText(this, R.string.error_generic, Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    private void confirmClearAll() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.clear_title)
                .setMessage(R.string.clear_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    try {
                        int removed = transactionDao.deleteAll();
                        loadData();
                        Snackbar.make(root, getString(R.string.clear_done, removed), Snackbar.LENGTH_LONG)
                                .setAnchorView(fab).show();
                    } catch (Exception e) {
                        Log.e(TAG, "Erro ao apagar dados", e);
                        Toast.makeText(this, R.string.error_delete, Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }
}
