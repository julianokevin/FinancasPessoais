package com.example.financaspessoais.ui;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.financaspessoais.R;
import com.example.financaspessoais.data.CategoryDao;
import com.example.financaspessoais.model.Category;
import com.example.financaspessoais.model.Transaction;
import com.example.financaspessoais.ui.adapters.CategoryAdapter;
import com.example.financaspessoais.util.Palette;
import com.example.financaspessoais.util.ViewUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

/** CRUD de categorias, separadas em abas de Despesas e Receitas. */
public class CategoriesActivity extends AppCompatActivity implements CategoryAdapter.Listener {

    private static final String TAG = "CategoriesActivity";

    private CategoryDao categoryDao;
    private CategoryAdapter adapter;
    private TextView tvEmpty;
    private int currentType = Transaction.TIPO_DESPESA;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_categories);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        categoryDao = new CategoryDao(this);
        tvEmpty = findViewById(R.id.tv_empty);

        RecyclerView recycler = findViewById(R.id.recycler_categories);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adapter = new CategoryAdapter(this);
        recycler.setAdapter(adapter);

        TabLayout tabs = findViewById(R.id.tabs);
        tabs.addTab(tabs.newTab().setText(R.string.expenses));
        tabs.addTab(tabs.newTab().setText(R.string.incomes));
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentType = tab.getPosition() == 0 ? Transaction.TIPO_DESPESA : Transaction.TIPO_RECEITA;
                loadCategories();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        FloatingActionButton fab = findViewById(R.id.fab_add_category);
        fab.setOnClickListener(v -> showCategoryDialog(null));

        loadCategories();
    }

    private void loadCategories() {
        try {
            List<Category> list = categoryDao.getByType(currentType);
            adapter.setItems(list);
            tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        } catch (Exception e) {
            Log.e(TAG, "Erro ao carregar categorias", e);
            Toast.makeText(this, R.string.error_load, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onCategoryClick(Category category) {
        showCategoryDialog(category);
    }

    @Override
    public void onCategoryDelete(Category category) {
        if (category.getUsageCount() > 0) {
            // regra de negócio: não excluir categoria que possui transações
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.category_in_use_title)
                    .setMessage(getString(R.string.category_in_use_message,
                            category.getName(), category.getUsageCount()))
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_category_title)
                .setMessage(getString(R.string.delete_category_message, category.getName()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (d, w) -> {
                    try {
                        categoryDao.delete(category.getId());
                        Toast.makeText(this, R.string.category_deleted, Toast.LENGTH_SHORT).show();
                        loadCategories();
                    } catch (Exception e) {
                        Log.e(TAG, "Erro ao excluir categoria", e);
                        Toast.makeText(this, R.string.error_delete, Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    /** Diálogo de criação/edição. Se existing == null, cria uma nova categoria. */
    private void showCategoryDialog(Category existing) {
        View view = getLayoutInflater().inflate(R.layout.dialog_category, null);
        TextInputLayout tilName = view.findViewById(R.id.til_category_name);
        TextInputEditText etName = view.findViewById(R.id.et_category_name);
        LinearLayout colorContainer = view.findViewById(R.id.color_container);

        final int[] selectedColor = {existing != null ? existing.getColor() : Palette.COLORS[0]};
        List<View> swatches = new ArrayList<>();
        for (int color : Palette.COLORS) {
            View swatch = new View(this);
            int size = ViewUtils.dp(this, 36);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMarginEnd(ViewUtils.dp(this, 10));
            swatch.setLayoutParams(params);
            swatch.setTag(color);
            swatch.setContentDescription(getString(R.string.color));
            swatch.setOnClickListener(v -> {
                selectedColor[0] = (Integer) v.getTag();
                updateSwatches(swatches, selectedColor[0]);
            });
            swatches.add(swatch);
            colorContainer.addView(swatch);
        }
        updateSwatches(swatches, selectedColor[0]);

        if (existing != null) {
            etName.setText(existing.getName());
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(existing == null ? R.string.new_category : R.string.edit_category)
                .setView(view)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null) // listener definido abaixo para validar antes de fechar
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText() == null ? "" : etName.getText().toString().trim();
            if (name.length() < 2) {
                tilName.setError(getString(R.string.error_category_name));
                return;
            }
            long excludeId = existing == null ? 0 : existing.getId();
            if (categoryDao.nameExists(name, currentType, excludeId)) {
                tilName.setError(getString(R.string.error_category_exists));
                return;
            }
            try {
                if (existing == null) {
                    categoryDao.insert(new Category(0, name, currentType, selectedColor[0]));
                    Toast.makeText(this, R.string.category_saved, Toast.LENGTH_SHORT).show();
                } else {
                    existing.setName(name);
                    existing.setColor(selectedColor[0]);
                    categoryDao.update(existing);
                    Toast.makeText(this, R.string.category_updated, Toast.LENGTH_SHORT).show();
                }
                dialog.dismiss();
                loadCategories();
            } catch (Exception e) {
                Log.e(TAG, "Erro ao salvar categoria", e);
                tilName.setError(getString(R.string.error_save));
            }
        }));
        dialog.show();
    }

    private void updateSwatches(List<View> swatches, int selected) {
        for (View swatch : swatches) {
            int color = (Integer) swatch.getTag();
            GradientDrawable drawable = ViewUtils.circle(color);
            boolean isSelected = color == selected;
            if (isSelected) {
                drawable.setStroke(ViewUtils.dp(this, 3), Color.parseColor("#212121"));
            }
            swatch.setBackground(drawable);
            swatch.setScaleX(isSelected ? 1.15f : 1f);
            swatch.setScaleY(isSelected ? 1.15f : 1f);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
