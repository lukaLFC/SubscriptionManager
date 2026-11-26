package android.singidunum.ac.subscriptionmanager;

import android.widget.EditText;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.textfield.TextInputLayout;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Date helpers.
 *
 * Dates are stored in the Realtime Database as a Long: epoch milliseconds at 00:00 UTC of the
 * chosen day. That is exactly what MaterialDatePicker returns, it sorts and compares correctly,
 * and it does not depend on locale or language. Everything here uses only java.util / java.text,
 * so it works on every API level the app supports (minSdk 24).
 */
public final class AppDates {

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");
    private static final String[] ENGLISH_MONTHS = {"january", "february", "march", "april", "may", "june",
            "july", "august", "september", "october", "november", "december"};

    private AppDates() {
    }

    public interface OnDatePicked {
        void onPicked(long utcMillis);
    }

    /** Today's date as a stored value (00:00 UTC of the user's current calendar day). */
    public static long today() {
        return MaterialDatePicker.todayInUtcMilliseconds();
    }

    /** Full date for display, e.g. "January 5, 2026" (localized). */
    public static String format(long utcMillis) {
        DateFormat format = DateFormat.getDateInstance(DateFormat.LONG, Locale.getDefault());
        format.setTimeZone(UTC);
        return format.format(utcMillis);
    }

    /** Month label used for the paid / unpaid month lists, e.g. "January 2026". */
    public static String formatMonth(long utcMillis) {
        SimpleDateFormat format = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        format.setTimeZone(UTC);
        return format.format(utcMillis);
    }

    /**
     * Every month from the month of {@code startUtcMillis} up to and including the current month.
     * A member who starts on any day of January owes January in full.
     */
    public static List<String> monthsFrom(long startUtcMillis) {
        List<String> months = new ArrayList<>();
        Calendar start = Calendar.getInstance(UTC);
        start.setTimeInMillis(startUtcMillis);
        Calendar now = Calendar.getInstance();

        int index = start.get(Calendar.YEAR) * 12 + start.get(Calendar.MONTH);
        int last = now.get(Calendar.YEAR) * 12 + now.get(Calendar.MONTH);

        Calendar cursor = Calendar.getInstance(UTC);
        cursor.clear();
        for (; index <= last; index++) {
            cursor.set(index / 12, index % 12, 1);
            months.add(formatMonth(cursor.getTimeInMillis()));
        }
        return months;
    }

    /**
     * Converts the old string format ("January" + "2026") to the new stored value.
     * Returns null when the strings are empty or cannot be understood.
     */
    @Nullable
    public static Long fromLegacy(@Nullable String month, @Nullable String year) {
        if (month == null || year == null) return null;
        int monthIndex = -1;
        String wanted = month.trim().toLowerCase(Locale.ENGLISH);
        for (int i = 0; i < ENGLISH_MONTHS.length; i++) {
            if (ENGLISH_MONTHS[i].equals(wanted)) {
                monthIndex = i;
                break;
            }
        }
        if (monthIndex < 0) return null;
        try {
            int yearValue = Integer.parseInt(year.trim());
            Calendar calendar = Calendar.getInstance(UTC);
            calendar.clear();
            calendar.set(yearValue, monthIndex, 1);
            return calendar.getTimeInMillis();
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Makes a text field open a Material date picker instead of the keyboard.
     * The field shows the chosen date; the picked value is handed to {@code listener}.
     */
    public static void attachPicker(FragmentActivity activity, TextInputLayout layout, EditText field,
                                    @Nullable Long initialUtcMillis, OnDatePicked listener) {
        if (initialUtcMillis != null) {
            field.setText(format(initialUtcMillis));
        }
        // The only way to change the value is the picker, so the field is never free text.
        final Long[] current = {initialUtcMillis};
        android.view.View.OnClickListener open = v -> {
            MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                    .setTitleText(R.string.select_date)
                    .setSelection(current[0] != null ? current[0] : today())
                    .build();
            picker.addOnPositiveButtonClickListener(selection -> {
                current[0] = selection;
                field.setText(format(selection));
                layout.setError(null);
                listener.onPicked(selection);
            });
            picker.show(activity.getSupportFragmentManager(), "date_picker");
        };
        field.setOnClickListener(open);
        layout.setEndIconOnClickListener(open);
    }
}
