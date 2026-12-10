package com.example.financaspessoais.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.financaspessoais.R;
import com.example.financaspessoais.data.TransactionDao;
import com.example.financaspessoais.model.CategoryTotal;
import com.example.financaspessoais.model.MonthTotal;
import com.example.financaspessoais.ui.charts.BarChartView;
import com.example.financaspessoais.ui.charts.PieChartView;
import com.example.financaspessoais.util.Formatters;
import com.example.financaspessoais.util.MonthRef;
import com.example.financaspessoais.util.ViewUtils;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.List;

/**
 * Relatórios financeiros: resumo do mês, gráfico de despesas por categoria
 * e gráfico de evolução dos últimos 6 meses. Permite compartilhar o relatório.
 */
public class ReportActivity extends AppCompatActivity {

    public static final String EXTRA_YEAR = "extra_year";
    public static final String EXTRA_MONTH = "extra_month";
    private static final String TAG = "ReportActivity";

    private TransactionDao dao;
    private MonthRef month;

    private TextView tvMonth, tvIncome, tvExpense, tvBalance, tvSavings, tvPieEmpty;
    private PieChartView pieChart;
    private BarChartView barChart;
    private LinearLayout legendContainer;

    // dados atuais, usados ao compartilhar
    private long currentIncome, currentExpense;
    private List<CategoryTotal> currentCategories = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dao = new TransactionDao(this);
        Bundle source = savedInstanceState != null ? savedInstanceState : getIntent().getExtras();
        if (source != null && source.containsKey(EXTRA_YEAR)) {
            month = new MonthRef(source.getInt(EXTRA_YEAR), source.getInt(EXTRA_MONTH));
        } else {
            month = MonthRef.current();
        }

        tvMonth = findViewById(R.id.tv_month);
        tvIncome = findViewById(R.id.tv_report_income);
        tvExpense = findViewById(R.id.tv_report_expense);
        tvBalance = findViewById(R.id.tv_report_balance);
        tvSavings = findViewById(R.id.tv_report_savings);
        tvPieEmpty = findViewById(R.id.tv_pie_empty);
        pieChart = findViewById(R.id.pie_chart);
        barChart = findViewById(R.id.bar_chart);
        legendContainer = findViewById(R.id.legend_container);

        ImageButton btnPrev = findViewById(R.id.btn_prev_month);
        ImageButton btnNext = findViewById(R.id.btn_next_month);
        btnPrev.setOnClickListener(v -> {
            month = month.previous();
            loadReport();
        });
        btnNext.setOnClickListener(v -> {
            month = month.next();
            loadReport();
        });

        loadReport();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(EXTRA_YEAR, month.year);
        outState.putInt(EXTRA_MONTH, month.month);
    }

    private void loadReport() {
        tvMonth.setText(month.label());
        try {
            long[] totals = dao.getTotals(month);
            currentIncome = totals[0];
            currentExpense = totals[1];
            long balance = currentIncome - currentExpense;

            tvIncome.setText(Formatters.money(currentIncome));
            tvExpense.setText(Formatters.money(currentExpense));
            tvBalance.setText(Formatters.money(balance));
            tvBalance.setTextColor(ContextCompat.getColor(this, balance >= 0 ? R.color.income : R.color.expense));
            tvSavings.setText(currentIncome > 0
                    ? Formatters.percent(balance * 100.0 / currentIncome)
                    : "—");

            // ---- Pizza: despesas por categoria ----
            currentCategories = dao.getExpensesByCategory(month);
            List<PieChartView.Slice> slices = new ArrayList<>();
            legendContainer.removeAllViews();
            for (CategoryTotal ct : currentCategories) {
                slices.add(new PieChartView.Slice(ct.getTotalCents(), ct.getColor()));
                addLegendRow(ct);
            }
            pieChart.setData(slices, Formatters.money(currentExpense), getString(R.string.total_expenses));
            tvPieEmpty.setVisibility(currentCategories.isEmpty() ? View.VISIBLE : View.GONE);

            // ---- Barras: últimos 6 meses ----
            List<BarChartView.Group> groups = new ArrayList<>();
            for (MonthTotal mt : dao.getLastMonths(month, 6)) {
                groups.add(new BarChartView.Group(mt.getMonth().shortLabel(),
                        mt.getIncomeCents(), mt.getExpenseCents()));
            }
            barChart.setData(groups);
        } catch (Exception e) {
            Log.e(TAG, "Erro ao gerar relatório", e);
            Toast.makeText(this, R.string.error_load, Toast.LENGTH_LONG).show();
        }
    }

    /** Cria uma linha da legenda: [cor] Categoria ........ R$ 100,00 (25,0%) */
    private void addLegendRow(CategoryTotal ct) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int pad = ViewUtils.dp(this, 6);
        row.setPadding(0, pad, 0, pad);

        View swatch = new View(this);
        int size = ViewUtils.dp(this, 12);
        LinearLayout.LayoutParams swatchParams = new LinearLayout.LayoutParams(size, size);
        swatchParams.setMarginEnd(ViewUtils.dp(this, 10));
        swatch.setLayoutParams(swatchParams);
        swatch.setBackground(ViewUtils.circle(ct.getColor()));

        TextView name = new TextView(this);
        name.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        name.setText(ct.getName());
        name.setTextColor(ContextCompat.getColor(this, R.color.text_primary));

        TextView value = new TextView(this);
        double pct = currentExpense > 0 ? ct.getTotalCents() * 100.0 / currentExpense : 0;
        value.setText(Formatters.money(ct.getTotalCents()) + "  (" + Formatters.percent(pct) + ")");
        value.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));

        row.addView(swatch);
        row.addView(name);
        row.addView(value);
        legendContainer.addView(row);
    }

    /** Gera um relatório em texto e abre o menu de compartilhamento do Android. */
    private void shareReport() {
        StringBuilder sb = new StringBuilder();
        sb.append(getString(R.string.share_report_header, month.label())).append("\n\n");
        sb.append("Receitas: ").append(Formatters.money(currentIncome)).append('\n');
        sb.append("Despesas: ").append(Formatters.money(currentExpense)).append('\n');
        sb.append("Saldo: ").append(Formatters.money(currentIncome - currentExpense)).append("\n\n");
        if (!currentCategories.isEmpty()) {
            sb.append("Despesas por categoria:\n");
            for (CategoryTotal ct : currentCategories) {
                sb.append("• ").append(ct.getName()).append(": ")
                        .append(Formatters.money(ct.getTotalCents())).append('\n');
            }
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_report_header, month.label()));
        intent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(intent, getString(R.string.share_report)));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_report, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_share) {
            shareReport();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
