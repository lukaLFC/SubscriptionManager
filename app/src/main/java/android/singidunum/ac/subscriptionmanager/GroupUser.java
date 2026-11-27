package android.singidunum.ac.subscriptionmanager;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Exclude;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GroupUser {
    private String name;
    // Start date as epoch milliseconds (00:00 UTC). See AppDates.
    private Long userStartDate;
    // Old string format, read-only (see Group).
    private String legacyStartMonth;
    private String legacyStartYear;
    private List<String> monthsPaid;
    private Integer totalMoneyGiven;
    private Integer totalMoneyOwed;
    private Integer tempMoneyGiven;
    private String uid;

    public GroupUser(String name, Long userStartDate, List<String> monthsPaid, Integer totalMoneyGiven, Integer totalMoneyOwed, Integer tempMoneyGiven, String uid) {
        this.name = name;
        this.userStartDate = userStartDate;
        this.monthsPaid = monthsPaid;
        this.totalMoneyGiven = totalMoneyGiven;
        this.totalMoneyOwed = totalMoneyOwed;
        this.tempMoneyGiven = tempMoneyGiven;
        this.uid = uid;
    }

    public GroupUser(String name, Long userStartDate, String uid) {
        this.name = name;
        this.userStartDate = userStartDate;
        this.uid = uid;
        this.totalMoneyGiven = 0;
    }


    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public GroupUser(){
        // Default constructor required for Firebase
    }

    public Long getUserStartDate() {
        return userStartDate;
    }

    public void setUserStartDate(Long userStartDate) {
        this.userStartDate = userStartDate;
    }

    /** @deprecated Read-only: old "userStartYear" string, e.g. "2026". */
    @Deprecated
    public void setUserStartYear(String userStartYear) {
        this.legacyStartYear = userStartYear;
    }

    /** @deprecated Read-only: old "userStartMonth" string, e.g. "January". */
    @Deprecated
    public void setUserStartMonth(String userStartMonth) {
        this.legacyStartMonth = userStartMonth;
    }

    /** The start date, falling back to the old month/year strings for records not yet migrated. */
    @Exclude
    public Long resolveStartDate() {
        if (userStartDate != null) return AppDates.startOfMonth(userStartDate);
        return AppDates.fromLegacy(legacyStartMonth, legacyStartYear);
    }

    /** One-time upgrade of a record that still has userStartMonth / userStartYear strings. */
    @Exclude
    public void migrateLegacyDates(DatabaseReference memberRef) {
        if (legacyStartMonth == null && legacyStartYear == null) return;
        Map<String, Object> update = new HashMap<>();
        Long resolved = resolveStartDate();
        if (resolved != null) update.put("userStartDate", resolved);
        update.put("userStartMonth", null);
        update.put("userStartYear", null);
        memberRef.updateChildren(update);
        legacyStartMonth = null;
        legacyStartYear = null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<String> getMonthsPaid() {
        return monthsPaid;
    }

    public void setMonthsPaid(List<String> monthsPaid) {
        this.monthsPaid = monthsPaid;
    }

    public Integer getTotalMoneyGiven() {
        return totalMoneyGiven;
    }

    public void setTotalMoneyGiven(Integer totalMoneyGiven) {
        this.totalMoneyGiven = totalMoneyGiven;
    }

    public Integer getTotalMoneyOwed() {
        return totalMoneyOwed;
    }

    public void setTotalMoneyOwed(Integer totalMoneyOwed) {
        this.totalMoneyOwed = totalMoneyOwed;
    }

    public Integer getTempMoneyGiven() {
        return tempMoneyGiven;
    }

    public void setTempMoneyGiven(Integer tempMoneyGiven) {
        this.tempMoneyGiven = tempMoneyGiven;
    }

    // Convert GroupUser object to a map representation
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("name", name);
        map.put("userStartDate", userStartDate);
        map.put("monthsPaid", monthsPaid);
        map.put("totalMoneyGiven", totalMoneyGiven);
        map.put("totalMoneyOwed", totalMoneyOwed);
        map.put("tempMoneyGiven", tempMoneyGiven);
        return map;
    }
}
