package com.example.financaspessoais.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.financaspessoais.R;
import com.example.financaspessoais.model.Quote;
import com.example.financaspessoais.network.QuoteService;
import com.example.financaspessoais.util.Formatters;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/**
 * Integração com API externa: mostra a cotação atual de moedas (AwesomeAPI)
 * e converte um valor em reais para cada moeda.
 */
public class QuotesActivity extends AppCompatActivity {

    private QuoteService service;
    private List<Quote> quotes = new ArrayList<>();

    private ProgressBar progress;
    private View errorView;
    private View contentView;
    private TextView tvError;
    private TextView tvUpdated;
    private TextView tvConversion;
    private LinearLayout quotesContainer;
    private TextInputEditText etConvert;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quotes);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        service = new QuoteService();
        progress = findViewById(R.id.progress);
        errorView = findViewById(R.id.error_view);
        contentView = findViewById(R.id.content_view);
        tvError = findViewById(R.id.tv_error);
        tvUpdated = findViewById(R.id.tv_updated);
        tvConversion = findViewById(R.id.tv_conversion);
        quotesContainer = findViewById(R.id.quotes_container);
        etConvert = findViewById(R.id.et_convert);

        MaterialButton btnRetry = findViewById(R.id.btn_retry);
        btnRetry.setOnClickListener(v -> loadQuotes());

        etConvert.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                updateConversion();
            }
        });

        loadQuotes();
    }

    private void loadQuotes() {
        progress.setVisibility(View.VISIBLE);
        errorView.setVisibility(View.GONE);
        contentView.setVisibility(View.GONE);

        service.fetchQuotes(new QuoteService.Callback() {
            @Override
            public void onSuccess(List<Quote> result) {
                if (isFinishing() || isDestroyed()) return;
                quotes = result;
                renderQuotes();
                progress.setVisibility(View.GONE);
                contentView.setVisibility(View.VISIBLE);
            }

            @Override
            public void onError(String message) {
                if (isFinishing() || isDestroyed()) return;
                tvError.setText(message);
                progress.setVisibility(View.GONE);
                errorView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void renderQuotes() {
        quotesContainer.removeAllViews();
        LayoutInflater inflater = getLayoutInflater();
        for (Quote q : quotes) {
            View card = inflater.inflate(R.layout.item_quote, quotesContainer, false);
            ((TextView) card.findViewById(R.id.tv_code)).setText(q.getCode());
            ((TextView) card.findViewById(R.id.tv_quote_name)).setText(q.getShortName());
            ((TextView) card.findViewById(R.id.tv_quote_range)).setText(getString(R.string.quote_range,
                    Formatters.money(q.getLow()), Formatters.money(q.getHigh())));
            ((TextView) card.findViewById(R.id.tv_quote_bid)).setText(Formatters.money(q.getBid()));

            TextView tvChange = card.findViewById(R.id.tv_quote_change);
            boolean up = q.getPctChange() >= 0;
            tvChange.setText(String.format(Formatters.PT_BR, "%s %.2f%%", up ? "▲" : "▼", Math.abs(q.getPctChange())));
            tvChange.setTextColor(ContextCompat.getColor(this, up ? R.color.income : R.color.expense));

            quotesContainer.addView(card);
        }
        if (!quotes.isEmpty()) {
            tvUpdated.setText(getString(R.string.updated_at, quotes.get(0).getCreateDate()));
        }
        updateConversion();
    }

    /** Converte o valor digitado em reais para cada moeda carregada. */
    private void updateConversion() {
        String text = etConvert.getText() == null ? "" : etConvert.getText().toString();
        long cents = Formatters.parseCents(text);
        if (cents <= 0 || quotes.isEmpty()) {
            tvConversion.setText(R.string.convert_hint);
            return;
        }
        double brl = cents / 100.0;
        StringBuilder sb = new StringBuilder();
        for (Quote q : quotes) {
            if (q.getBid() <= 0) continue;
            if (sb.length() > 0) sb.append('\n');
            sb.append(q.getShortName()).append(": ").append(Formatters.foreign(brl / q.getBid(), q.getCode()));
        }
        tvConversion.setText(sb.toString());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_quotes, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_refresh) {
            loadQuotes();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        service.shutdown(); // encerra a thread de rede
    }
}
