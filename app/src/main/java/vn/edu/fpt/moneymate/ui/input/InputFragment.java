package vn.edu.fpt.moneymate.ui.input;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.RelativeLayout;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import vn.edu.fpt.moneymate.R;
import vn.edu.fpt.moneymate.adapter.CategoryAdapter;
import vn.edu.fpt.moneymate.model.Category;
import vn.edu.fpt.moneymate.model.Transaction;
import vn.edu.fpt.moneymate.network.ApiService;
import vn.edu.fpt.moneymate.network.RetrofitClient;

public class InputFragment extends Fragment implements CategoryAdapter.OnCategorySelectedListener {
    private TabLayout tabLayout;
    private View layoutExpense, layoutIncome;
    private Button buttonSave;
    private MaterialCardView cardAiInput;

    private RecyclerView recyclerExpenseCategories, recyclerIncomeCategories;
    private CategoryAdapter expenseAdapter, incomeAdapter;
    private Category selectedExpenseCategory = null;
    private Category selectedIncomeCategory = null;
    private TextInputEditText editTextAmountExpense, editTextAmountIncome;
    private TextInputEditText activeAmountEditText = null;

    private TextView textDateValueExpense, textNoteValueExpense;
    private TextView textDateValueIncome, textNoteValueIncome;

    private RelativeLayout dateRowExpense, noteRowExpense;
    private RelativeLayout dateRowIncome, noteRowIncome;

    private String currentNoteExpense = "";
    private String currentNoteIncome = "";

    private Calendar selectedDateCalendar;
    private ApiService apiService;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Lắng nghe kết quả từ CalculatorDialogFragment
        getChildFragmentManager().setFragmentResultListener(
                CalculatorDialogFragment.REQUEST_KEY,
                this,
                (requestKey, bundle) -> {
                    String result = bundle.getString(CalculatorDialogFragment.KEY_RESULT);
                    if (result != null && activeAmountEditText != null) {
                        activeAmountEditText.setText(result);
                    }
                    activeAmountEditText = null;
                });

        // Lắng nghe kết quả từ NoteInputDialogFragment
        getChildFragmentManager().setFragmentResultListener(
                NoteInputDialogFragment.REQUEST_KEY,
                this,
                (requestKey, bundle) -> {
                    String noteResult = bundle.getString(NoteInputDialogFragment.KEY_RESULT_NOTE);
                    if (noteResult != null) {
                        if (tabLayout != null && tabLayout.getSelectedTabPosition() == 0) {
                            currentNoteExpense = noteResult;
                        } else {
                            currentNoteIncome = noteResult;
                        }
                        updateNoteDisplay();
                    }
                });
    }

    @Override
    public void onCategoryDeselected() {
        selectedExpenseCategory = null;
        selectedIncomeCategory = null;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_input, container, false);

        selectedDateCalendar = Calendar.getInstance();
        if (getContext() != null) {
            apiService = RetrofitClient.getClient(getContext()).create(ApiService.class);
        }

        // Map main views
        tabLayout = root.findViewById(R.id.tab_layout_input);
        layoutExpense = root.findViewById(R.id.layout_expense);
        layoutIncome = root.findViewById(R.id.layout_income);
        buttonSave = root.findViewById(R.id.button_save);
        cardAiInput = layoutExpense.findViewById(R.id.card_ai_input);

        // Map inputs
        recyclerExpenseCategories = layoutExpense.findViewById(R.id.recycler_view_category_expense);
        recyclerIncomeCategories = layoutIncome.findViewById(R.id.recycler_view_category_income);
        editTextAmountExpense = layoutExpense.findViewById(R.id.edit_text_amount_expense);
        editTextAmountIncome = layoutIncome.findViewById(R.id.edit_text_amount_income);

        // Date & Note rows
        dateRowExpense = layoutExpense.findViewById(R.id.row_date);
        noteRowExpense = layoutExpense.findViewById(R.id.row_note);
        textDateValueExpense = layoutExpense.findViewById(R.id.text_date_value);
        textNoteValueExpense = layoutExpense.findViewById(R.id.text_note_value);

        dateRowIncome = layoutIncome.findViewById(R.id.row_date);
        noteRowIncome = layoutIncome.findViewById(R.id.row_note);
        textDateValueIncome = layoutIncome.findViewById(R.id.text_date_value);
        textNoteValueIncome = layoutIncome.findViewById(R.id.text_note_value);

        setupTabs();
        setupRecyclerViews();
        updateDateDisplay();
        updateNoteDisplay();
        setupClickListeners();

        cardAiInput.setOnClickListener(v -> openAiInputDialog());
        buttonSave.setOnClickListener(v -> handleSaveManualTransaction());

        return root;
    }

    private void setupTabs() {
        tabLayout.removeAllTabs();
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_expense));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_income));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                boolean isExpense = (tab.getPosition() == 0);
                layoutExpense.setVisibility(isExpense ? View.VISIBLE : View.GONE);
                layoutIncome.setVisibility(isExpense ? View.GONE : View.VISIBLE);
                buttonSave.setText(isExpense ? R.string.btn_save_expense : R.string.btn_save_income);
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        tabLayout.selectTab(tabLayout.getTabAt(0));
        layoutExpense.setVisibility(View.VISIBLE);
        layoutIncome.setVisibility(View.GONE);
        buttonSave.setText(R.string.btn_save_expense);
    }

    private void setupRecyclerViews() {
        recyclerExpenseCategories.setLayoutManager(new GridLayoutManager(getContext(), 4));
        List<Category> expenseList = getExpenseCategories();
        expenseAdapter = new CategoryAdapter(getContext(), expenseList, this);
        recyclerExpenseCategories.setAdapter(expenseAdapter);

        // 2. Cài đặt cho Income Categories
        recyclerIncomeCategories.setLayoutManager(new GridLayoutManager(getContext(), 4));
        List<Category> incomeList = getIncomeCategories();
        incomeAdapter = new CategoryAdapter(getContext(), incomeList, this);
        recyclerIncomeCategories.setAdapter(incomeAdapter);
    }

    @Override
    public void onCategorySelected(Category category) {
        // Hàm này được gọi bởi Adapter khi một category được chọn
        Log.d("InputFragment", "Category Selected: " + category.getName() + " (Type: " + category.getType() + ")");
        // Lưu lại category đang được chọn dựa trên type
        if ("expense".equals(category.getType())) {
            selectedExpenseCategory = category;
            selectedIncomeCategory = null; // Bỏ chọn bên kia nếu có
            if (incomeAdapter != null) incomeAdapter.clearSelection(); // Cập nhật UI adapter kia
        } else if ("income".equals(category.getType())) {
            selectedIncomeCategory = category;
            selectedExpenseCategory = null; // Bỏ chọn bên kia nếu có
            if (expenseAdapter != null) expenseAdapter.clearSelection(); // Cập nhật UI adapter kia
        }
    }
    private List<Category> getExpenseCategories() {
        List<Category> list = new ArrayList<>();
        list.add(new Category("Ăn uống", R.drawable.ic_category_food, "expense"));
        list.add(new Category("Đi lại", R.drawable.ic_category_transport, "expense"));
        list.add(new Category("Mua sắm", R.drawable.ic_category_shopping, "expense"));
        list.add(new Category("Giải trí", R.drawable.ic_category_entertainment, "expense"));
        list.add(new Category("Hóa đơn", R.drawable.ic_category_bills, "expense"));
        list.add(new Category("Y tế", R.drawable.ic_category_health, "expense"));
        list.add(new Category("Giáo dục", R.drawable.ic_category_education, "expense"));
        list.add(new Category("Khác", R.drawable.ic_category_other, "expense"));
        return list;
    }

    private List<Category> getIncomeCategories() {
        List<Category> list = new ArrayList<>();
        list.add(new Category("Tiền lương", R.drawable.ic_income_salary, "income"));
        list.add(new Category("Phụ cấp", R.drawable.ic_income_allowance, "income"));
        list.add(new Category("Tiền thưởng", R.drawable.ic_income_bonus, "income"));
        list.add(new Category("Đầu tư", R.drawable.ic_income_investment, "income"));
        list.add(new Category("Khác", R.drawable.ic_category_other, "income"));
        return list;
    }

    private void openAiInputDialog() {
        AiInputDialogFragment dialog = new AiInputDialogFragment();
        dialog.show(getParentFragmentManager(), "AiInputDialogFragment");
    }

    private void updateDateDisplay() {
        if (selectedDateCalendar == null) return;
        SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy (EEE)", Locale.getDefault());
        String formatted = displayFormat.format(selectedDateCalendar.getTime());
        if (textDateValueExpense != null) textDateValueExpense.setText(formatted);
        if (textDateValueIncome != null) textDateValueIncome.setText(formatted);
    }

    private void updateNoteDisplay() {
        if (textNoteValueExpense != null)
            textNoteValueExpense.setText(currentNoteExpense.isEmpty()
                    ? getString(R.string.hint_note) : currentNoteExpense);

        if (textNoteValueIncome != null)
            textNoteValueIncome.setText(currentNoteIncome.isEmpty()
                    ? getString(R.string.hint_note) : currentNoteIncome);
    }

    private void setupClickListeners() {
        setupDateClickListener();
        setupNoteClickListener();
        setupAmountClickListeners();
    }

    private void setupDateClickListener() {
        View.OnClickListener dateClickListener = v -> {
            Calendar cal = (selectedDateCalendar != null) ? selectedDateCalendar : Calendar.getInstance();
            DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
                selectedDateCalendar.set(year, month, dayOfMonth);
                updateDateDisplay();
            };
            if (getContext() != null) {
                new DatePickerDialog(getContext(), dateSetListener,
                        cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
                        .show();
            }
        };
        if (dateRowExpense != null) dateRowExpense.setOnClickListener(dateClickListener);
        if (dateRowIncome != null) dateRowIncome.setOnClickListener(dateClickListener);
    }

    private void setupNoteClickListener() {
        View.OnClickListener noteClickListener = v -> {
            String noteToEdit = (tabLayout.getSelectedTabPosition() == 0)
                    ? currentNoteExpense : currentNoteIncome;
            NoteInputDialogFragment dialog = NoteInputDialogFragment.newInstance(noteToEdit);
            dialog.show(getChildFragmentManager(), "NoteInputDialog");
        };
        if (noteRowExpense != null) noteRowExpense.setOnClickListener(noteClickListener);
        if (noteRowIncome != null) noteRowIncome.setOnClickListener(noteClickListener);
    }

    private void setupAmountClickListeners() {
        View.OnClickListener amountClickListener = v -> {
            activeAmountEditText = (TextInputEditText) v;
            String currentValue = activeAmountEditText.getText().toString().replaceAll("[^\\d.]", "");
            if (currentValue.isEmpty() || currentValue.equals("0")) currentValue = "";
            CalculatorDialogFragment dialog = CalculatorDialogFragment.newInstance(currentValue);
            dialog.show(getChildFragmentManager(), "CalculatorDialog");
        };
        if (editTextAmountExpense != null) {
            editTextAmountExpense.setFocusable(false);
            editTextAmountExpense.setClickable(true);
            editTextAmountExpense.setOnClickListener(amountClickListener);
        }
        if (editTextAmountIncome != null) {
            editTextAmountIncome.setFocusable(false);
            editTextAmountIncome.setClickable(true);
            editTextAmountIncome.setOnClickListener(amountClickListener);
        }
    }

    private void handleSaveManualTransaction() {
        final boolean isExpense = (tabLayout.getSelectedTabPosition() == 0);
        String type = isExpense ? "expense" : "income";
        Category selectedCategory;
        if (tabLayout.getSelectedTabPosition() == 0) { // Expense tab
            type = "expense";
            selectedCategory = selectedExpenseCategory;
        } else { // Income tab
            type = "income";
            selectedCategory = selectedIncomeCategory;
        }

        TextInputEditText amountEditText = isExpense ? editTextAmountExpense : editTextAmountIncome;
        CategoryAdapter categoryAdapter = isExpense ? expenseAdapter : incomeAdapter;
        String note = isExpense ? currentNoteExpense : currentNoteIncome;

        if (selectedDateCalendar == null) {
            Toast.makeText(getContext(), "Vui lòng chọn ngày", Toast.LENGTH_SHORT).show();
            return;
        }

        if (amountEditText == null || categoryAdapter == null) {
            Toast.makeText(getContext(), "Lỗi giao diện", Toast.LENGTH_SHORT).show();
            return;
        }

        String amountString = amountEditText.getText() != null ? amountEditText.getText().toString().trim() : "";
        if (TextUtils.isEmpty(amountString) || amountString.equals("0")) {
            amountEditText.setError("Nhập số tiền > 0");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountString.replaceAll("[^\\d.]", ""));
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            amountEditText.setError("Số tiền không hợp lệ");
            return;
        }

        if (selectedCategory == null) {
            // **THAY THẾ TOAST BẰNG ALERTDIALOG**
            // Toast.makeText(getContext(), "Vui lòng chọn danh mục", Toast.LENGTH_SHORT).show();
            if (getContext() != null) { // Kiểm tra context trước khi tạo Dialog
                new androidx.appcompat.app.AlertDialog.Builder(getContext())
                        .setTitle("Thiếu thông tin")
                        .setMessage("Vui lòng chọn một danh mục trước khi lưu.")
                        .setPositiveButton("OK", null)
                        .show();
            }

            return; // Dừng lại không lưu
        }

        double finalAmount = isExpense ? -amount : amount;
        String description = (note == null || note.isEmpty()) ? selectedCategory.getName() : note;

        Transaction transaction = new Transaction(type, selectedCategory.getName(), description, finalAmount);
        transaction.setDate(selectedDateCalendar.getTime());

        buttonSave.setEnabled(false);
        buttonSave.setText("Đang lưu...");

        if (apiService == null) {
            Toast.makeText(getContext(), "Lỗi kết nối mạng", Toast.LENGTH_SHORT).show();
            buttonSave.setEnabled(true);
            buttonSave.setText(isExpense ? R.string.btn_save_expense : R.string.btn_save_income);
            return;
        }

        Call<Transaction> call = apiService.saveSingleTransaction(transaction);
        call.enqueue(new Callback<Transaction>() {
            @Override
            public void onResponse(Call<Transaction> call, Response<Transaction> response) {
                if (!isAdded() || getContext() == null) return;
                buttonSave.setEnabled(true);
                buttonSave.setText(isExpense ? R.string.btn_save_expense : R.string.btn_save_income);
                if (response.isSuccessful()) {
                    Toast.makeText(getContext(), "Đã lưu giao dịch!", Toast.LENGTH_SHORT).show();
                    resetInputForm();
                } else {
                    Toast.makeText(getContext(), "Lỗi lưu từ server: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Transaction> call, Throwable t) {
                if (!isAdded() || getContext() == null) return;
                buttonSave.setEnabled(true);
                buttonSave.setText(isExpense ? R.string.btn_save_expense : R.string.btn_save_income);
                Toast.makeText(getContext(), "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resetInputForm() {
        if (editTextAmountExpense != null) editTextAmountExpense.setText(R.string.hint_amount);
        if (editTextAmountIncome != null) editTextAmountIncome.setText(R.string.hint_amount);
        // Reset notes
        currentNoteExpense = "";
        currentNoteIncome = "";
        updateNoteDisplay();

        // Reset amount
        if (editTextAmountExpense != null) editTextAmountExpense.setText("");
        if (editTextAmountIncome != null) editTextAmountIncome.setText("");

        // Clear category selections
        if (expenseAdapter != null) expenseAdapter.clearSelection();
        if (incomeAdapter != null) incomeAdapter.clearSelection();

        selectedExpenseCategory = null;
        selectedIncomeCategory = null;
        // Reset date to today
        selectedDateCalendar = Calendar.getInstance();
        updateDateDisplay();
    }
}
