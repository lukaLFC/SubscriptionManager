package android.singidunum.ac.subscriptionmanager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GroupUser {
    private String name;
    private String userStartMonth;
    private String userStartYear;
    private List<String> monthsPaid;
    private Integer totalMoneyGiven;
    private Integer totalMoneyOwed;
    private Integer tempMoneyGiven;
    private String uid;

    public GroupUser(String name, String userStartMonth, String userStartYear, List<String> monthsPaid, Integer totalMoneyGiven, Integer totalMoneyOwed, Integer tempMoneyGiven, String uid) {
        this.name = name;
        this.userStartMonth = userStartMonth;
        this.userStartYear = userStartYear;
        this.monthsPaid = monthsPaid;
        this.totalMoneyGiven = totalMoneyGiven;
        this.totalMoneyOwed = totalMoneyOwed;
        this.tempMoneyGiven = tempMoneyGiven;
        this.uid = uid;
    }

    public GroupUser(String name, String userStartMonth, String userStartYear, String uid) {
        this.name = name;
        this.userStartMonth = userStartMonth;
        this.userStartYear = userStartYear;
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

    public String getUserStartYear() {
        return userStartYear;
    }

    public void setUserStartYear(String userStartYear) {
        this.userStartYear = userStartYear;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUserStartMonth() {
        return userStartMonth;
    }

    public void setUserStartMonth(String userStartMonth) {
        this.userStartMonth = userStartMonth;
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
        map.put("startMonth", userStartMonth);
        map.put("monthsPaid", monthsPaid);
        map.put("totalMoneyGiven", totalMoneyGiven);
        map.put("totalMoneyOwed", totalMoneyOwed);
        map.put("tempMoneyGiven", tempMoneyGiven);
        return map;
    }
}
