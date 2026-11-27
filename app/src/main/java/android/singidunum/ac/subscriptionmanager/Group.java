package android.singidunum.ac.subscriptionmanager;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Exclude;
import com.google.firebase.database.IgnoreExtraProperties;

import java.util.HashMap;
import java.util.Map;

@IgnoreExtraProperties
public class Group {
    private String uid;
    private String groupName;
    private String adminId;
    private Boolean status;
    private Integer price;
    private Integer maxPeople;
    private Map<String, GroupUser> groupUsers;
    private Map<String, Boolean> adminHasSeen;
    // Start date as epoch milliseconds (00:00 UTC). See AppDates.
    private Long groupStartDate;

    // Old string format. Only ever read (setters), never written (no getters), so existing
    // data keeps working until it is migrated by migrateLegacyDates().
    private String legacyStartMonth;
    private String legacyStartYear;

    public Integer getPrice() {
        return price;
    }

    public Long getGroupStartDate() {
        return groupStartDate;
    }

    public void setGroupStartDate(Long groupStartDate) {
        this.groupStartDate = groupStartDate;
    }

    /** @deprecated Read-only: old "groupStartMonth" string, e.g. "January". */
    @Deprecated
    public void setGroupStartMonth(String groupStartMonth) {
        this.legacyStartMonth = groupStartMonth;
    }

    /** @deprecated Read-only: old "groupStartYear" string, e.g. "2026". */
    @Deprecated
    public void setGroupStartYear(String groupStartYear) {
        this.legacyStartYear = groupStartYear;
    }

    /** The start date, falling back to the old month/year strings for records not yet migrated. */
    @Exclude
    public Long resolveStartDate() {
        if (groupStartDate != null) return AppDates.startOfMonth(groupStartDate);
        return AppDates.fromLegacy(legacyStartMonth, legacyStartYear);
    }

    /**
     * One-time upgrade of a record that still has the old groupStartMonth / groupStartYear strings:
     * writes groupStartDate and removes the two old keys. Does nothing for migrated records.
     */
    @Exclude
    public void migrateLegacyDates(DatabaseReference groupRef) {
        if (legacyStartMonth == null && legacyStartYear == null) return;
        Map<String, Object> update = new HashMap<>();
        Long resolved = resolveStartDate();
        if (resolved != null) update.put("groupStartDate", resolved);
        update.put("groupStartMonth", null);
        update.put("groupStartYear", null);
        groupRef.updateChildren(update);
        legacyStartMonth = null;
        legacyStartYear = null;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Integer getMaxPeople() {
        return maxPeople;
    }

    public void setMaxPeople(Integer maxPeople) {
        this.maxPeople = maxPeople;
    }

    public Group(String uid, String groupName, String adminId, Boolean status) {
        this.uid = uid;
        this.groupName = groupName;
        this.adminId = adminId;
        this.status = status;
        this.price = 0;
        this.maxPeople = 0;
        this.groupUsers = new HashMap<>();
        this.adminHasSeen = new HashMap<>();
    }

    public String getAdminId() {
        return adminId;
    }

    public void setAdminId(String adminId) {
        this.adminId = adminId;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public Group() {
    }

    public Group(String uid, String groupName) {
        this.uid = uid;
        this.groupName = groupName;
        this.groupUsers = new HashMap<>();
        this.adminHasSeen = new HashMap<>();
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    @Exclude
    public Map<String, GroupUser> getGroupUsers() {
        return groupUsers;
    }

    @Exclude
    public void setGroupUsers(Map<String, GroupUser> groupUsers) {
        this.groupUsers = groupUsers;
    }

    // Convert groupUsers map to a format that Firebase can handle
    public Map<String, Map<String, Object>> convertGroupUsersToMap() {
        Map<String, Map<String, Object>> convertedMap = new HashMap<>();
        for (Map.Entry<String, GroupUser> entry : groupUsers.entrySet()) {
            convertedMap.put(entry.getKey(), entry.getValue().toMap());
        }
        return convertedMap;
    }

    public Map<String, Boolean> getAdminHasSeen() {
        return adminHasSeen;
    }

    public void setAdminHasSeen(Map<String, Boolean> adminHasSeen) {
        this.adminHasSeen = adminHasSeen;
    }

    public void addAdminHasSeen(String date){
        if (this.adminHasSeen == null) {
            this.adminHasSeen = new HashMap<>(); // Initialize the map if it's null
        }
        this.adminHasSeen.put(date, false);
    }

    public void removeMonthAdminHasSeen(String month){
        if (adminHasSeen != null) {
            this.adminHasSeen.remove(month);
        }
    }

    public void updateAdminHasSeen(String month, Boolean seen){
        this.adminHasSeen.put(month, seen);
    }
}

