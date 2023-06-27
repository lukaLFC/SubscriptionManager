package android.singidunum.ac.subscriptionmanager;

import java.util.HashMap;
import java.util.Map;

public class User {
    String uid, firstName, lastName, userName, email, password;
    String profileImageUrl;
    private Map<String, String> groupIds; // to store the Group ids

    public User() {
    }
    public User(String uid, String firstName, String lastName, String userName, String email, String password, String profileImageUrl) {
        this.uid = uid;
        this.firstName = firstName;
        this.lastName = lastName;
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.profileImageUrl = profileImageUrl;
        groupIds = new HashMap<>();
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public Map<String, String> getGroupIds() {
        return groupIds;
    }

    public void setGroupIds(Map<String, String> groupIds) {
        this.groupIds = groupIds;
    }
}
