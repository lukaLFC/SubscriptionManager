package android.singidunum.ac.subscriptionmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import com.google.android.material.card.MaterialCardView;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Map;

public class NotificationsFragment extends Fragment {

    FirebaseAuth mAuth;
    FirebaseUser currentUser;
    FirebaseDatabase db;
    DatabaseReference userRef;
    DatabaseReference groupRef;
    DatabaseReference groupUserRef;
    private ViewGroup container;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_notifications, container, false);

        initialisation(view);
        loadUserGroups();

        return view;
    }

    private void initialisation(View view) {
        db = FirebaseDatabase.getInstance("https://subscription-manager-507cb-default-rtdb.europe-west1.firebasedatabase.app/");
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        String uid = currentUser.getUid();
        userRef = db.getReference("User").child(uid);
        groupRef = db.getReference("groups");
        container = view.findViewById(R.id.container_notifications);
    }

    private void loadUserGroups() {
        Query userGroupsQuery = groupRef.orderByChild("adminId").equalTo(currentUser.getUid());

        // Get the current month and year
        LocalDate currentDate = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            currentDate = LocalDate.now();
        }
        int currentMonth = 0;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            currentMonth = currentDate.getMonthValue();
        }
        int currentYear = 0;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            currentYear = currentDate.getYear();
        }

        // Convert the current month number to string representation
        String currentMonthString = "";
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            currentMonthString = currentDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        }

        String currentYearString = String.valueOf(currentYear);

        String currentDateString = currentMonthString + " " + currentYearString;
        userGroupsQuery.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Clear existing card views
                container.removeAllViews();

                // Iterate over the retrieved groups and create card views dynamically
                for (DataSnapshot groupSnapshot : dataSnapshot.getChildren()) {
                    Group group = groupSnapshot.getValue(Group.class);
                    if (group != null) {
                        if (group.getAdminHasSeen() == null || group.getAdminHasSeen().isEmpty() || !group.getAdminHasSeen().containsKey(currentDateString)) {
                            group.addAdminHasSeen(currentDateString);
                            groupSnapshot.getRef().child("adminHasSeen").setValue(group.getAdminHasSeen());
                        }
                        if(group.getAdminHasSeen().containsKey(currentDateString) && !group.getAdminHasSeen().get(currentDateString)){
                            for (Map.Entry<String, Boolean> entry : group.getAdminHasSeen().entrySet()) {
                                String key = entry.getKey();
                                Boolean value = entry.getValue();
                                if (!value) {
                                    // for each month that is not yet clicked by the user (that is false) => create a cardViewNotification
                                    MaterialCardView cardView = createCardView(group, key); // NETFLIX has some users that haven't payed for JUNE!
                                    container.addView(cardView);
                                }
                            }
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle the error, if needed
            }
        });
    }

    private MaterialCardView createCardView(Group group, String month) {
        // Inflate the card view layout
        LayoutInflater inflater = LayoutInflater.from(getContext());
        MaterialCardView cardView = (MaterialCardView) inflater.inflate(R.layout.cardview_notifications, container, false);

        TextView title = cardView.findViewById(R.id.tv_group_info);
        title.setText(getString(R.string.unpaid_for_month, month));

        TextView groupName = cardView.findViewById(R.id.tv_group_name);
        groupName.setText(group.getGroupName());

        // Set an OnClickListener for the card view
        cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                group.updateAdminHasSeen(month, true);
                groupRef.child(group.getUid()).child("adminHasSeen").setValue(group.getAdminHasSeen());

                // Start the ViewGroupActivity and pass the group information
                Intent intent = new Intent(getContext(), ViewGroupActivity.class);
                intent.putExtra("uid", group.getUid()); // Pass the group UID
                intent.putExtra("adminId", group.getAdminId());
                startActivity(intent);
            }
        });
        return cardView;
    }
}