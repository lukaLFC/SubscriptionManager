package android.singidunum.ac.subscriptionmanager;

public class Group {
    private String uid;
    private String groupName;

    public Group() {
    }

    public Group(String uid, String groupName) {
        this.uid = uid;
        this.groupName = groupName;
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
}

