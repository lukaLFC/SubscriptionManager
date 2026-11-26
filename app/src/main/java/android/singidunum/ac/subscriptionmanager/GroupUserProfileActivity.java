package android.singidunum.ac.subscriptionmanager;

import static android.icu.lang.UCharacter.GraphemeClusterBreak.V;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class GroupUserProfileActivity extends AppCompatActivity {

    Toolbar toolbar;
    String groupUid;
    String groupUserUid;
    String groupAdminId;
    FirebaseAuth mAuth;
    FirebaseUser currentUser;
    FirebaseDatabase db;
    DatabaseReference groupsRef;
    DatabaseReference groupUsersRef;
    GroupUser groupUser;
    Group group;
    TextView TextViewGroupUserMemberSince;
    TextView TextViewGroupUserBalance;
    Button ButtonGroupUserMonthsPayed;
    Button ButtonGroupUserMonthsNotPayed;
    Button ButtonGroupUserAddPayment;
    private ViewGroup containerMonthsPayed;
    private ViewGroup containerMonthsNotPayed;
    private static final DateTimeFormatter MONTH_YEAR_FORMATTER = DateTimeFormatter.ofPattern("MMMM yyyy");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_user_profile);

        // Retrieve the group information from the intent extras
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            groupUid = extras.getString("groupUid");
            groupAdminId = extras.getString("adminId");
            groupUserUid = extras.getString("groupUserUid");

            initialisation();
            actionBar();
            retrieveCurrentGroupUserDetails();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_user_group, menu);
        MenuItem deleteMenuItem = menu.findItem(R.id.menu_group_user_delete);

        String currentUserId = currentUser.getUid();

        if (groupAdminId != null && groupAdminId.equals(currentUserId)) {
            deleteMenuItem.setVisible(true);
        } else {
            deleteMenuItem.setVisible(false);
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_group_user_delete) {
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
            builder.setTitle(R.string.dialog_delete_member_title);
            builder.setMessage(R.string.dialog_delete_member_message);
            builder.setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    // User confirmed the deletion, proceed with deleting the group
                    deleteGroupUser(groupUid, groupUserUid);
                }
            });
            builder.setNegativeButton(R.string.cancel, null);
            builder.show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void deleteGroupUser(String groupUid, String groupUserUid) {
        DatabaseReference groupUserRef = db.getReference("groupUsers").child(groupUid).child(groupUserUid);
        groupUserRef.removeValue(new DatabaseReference.CompletionListener() {
            @Override
            public void onComplete(@Nullable DatabaseError error, @NonNull DatabaseReference ref) {
                if (error == null) {
                    // Deletion successful
                    Toast.makeText(GroupUserProfileActivity.this, "Group user deleted successfully", Toast.LENGTH_SHORT).show();
                    // Finish the activity or perform any additional actions
                    finish();
                } else {
                    // Deletion failed
                    Toast.makeText(GroupUserProfileActivity.this, "Failed to delete group use", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void initialisation() {

        toolbar = findViewById(R.id.tb_group_user_name);
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        db = FirebaseDatabase.getInstance("https://subscription-manager-507cb-default-rtdb.europe-west1.firebasedatabase.app/");
        groupsRef = db.getReference("groups").child(groupUid);
        groupUsersRef = db.getReference("groupUsers").child(groupUid); // reference svih usera te grupe
        TextViewGroupUserMemberSince = findViewById(R.id.tv_group_user_member_since);
        TextViewGroupUserBalance = findViewById(R.id.tv_group_user_balance);
        ButtonGroupUserMonthsPayed = findViewById(R.id.btn_months_payed);
        ButtonGroupUserMonthsNotPayed = findViewById(R.id.btn_months_not_payed);
        ButtonGroupUserAddPayment = findViewById(R.id.btn_group_user_add_payment);
        containerMonthsPayed = findViewById(R.id.months_payed_container);
        containerMonthsNotPayed = findViewById(R.id.months_not_payed_container);
    }

    private void retrieveCurrentGroupUserDetails() {
        groupUsersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Retrieve the groupUser details from the dataSnapshot
                List<GroupUser> groupUsers = new ArrayList<>();

                if (dataSnapshot.exists()) {
                    // Iterate over the children of the dataSnapshot to retrieve each GroupUser object
                    for (DataSnapshot childSnapshot : dataSnapshot.getChildren()) {
                        GroupUser groupUser = childSnapshot.getValue(GroupUser.class);
                        if (groupUser != null) {
                            groupUsers.add(groupUser);
                        }
                    }
                }

                // Iterate over the groupUsers list
                for (GroupUser user : groupUsers) {
                    if (user.getUid().equals(groupUserUid)) {
                        groupUser = user;
                        groupsRef.addValueEventListener(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot snapshot) {
                                if (snapshot.exists()) {
                                    group = snapshot.getValue(Group.class);
                                    // Set the toolbar's title here
                                    toolbar.setTitle(groupUser.getName());
                                    TextViewGroupUserMemberSince.setText(groupUser.getUserStartMonth() + " " + user.getUserStartYear());

                                    groupUserMonthsPayed();

                                    Integer balance = groupUser.getTotalMoneyGiven() - groupUser.getTotalMoneyOwed();
                                    TextViewGroupUserBalance.setText(balance.toString() + " din");

                                    ButtonGroupUserAddPayment.setOnClickListener(new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            showDialog();
                                        }
                                    });

                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {

                            }
                        });

                        break;
                    }
                }
            }

            private void groupUserMonthsPayed() {
                String currentMonth = getCurrentMonth();
                String currentYear = getCurrentYear();
                String userStartMonth = groupUser.getUserStartMonth();
                String userStartYear = groupUser.getUserStartYear();

                ArrayList<String> userMonths = new ArrayList<String>();
                userMonths = calculateUserMonths(currentMonth, currentYear, userStartMonth, userStartYear);

                ArrayList<String> userMonthsPayed = new ArrayList<>();
                ArrayList<String> userMonthsNotPayed = new ArrayList<>();

                Integer userMonthsPayedInt = groupUser.getTotalMoneyGiven() / group.getPrice();
                groupUser.setTotalMoneyOwed(group.getPrice() * userMonths.size());

                int i = 0;
                while (i < userMonths.size() && i < userMonthsPayedInt) {
                    userMonthsPayed.add(userMonths.get(i));
                    i++;
                }

                while (i < userMonths.size()) {
                    userMonthsNotPayed.add(userMonths.get(i));
                    i++;
                }

                // Clear the container before adding the CardViews
                containerMonthsPayed.removeAllViews();

                ButtonGroupUserMonthsPayed.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (ButtonGroupUserMonthsPayed.getText().equals("Show more")) {
                            ButtonGroupUserMonthsPayed.setText("Show less");
                            // Iterate over the groupUsers' monthsPayed
                            for (String userMonthPayed : userMonthsPayed) {
                                MaterialCardView cardView = createMonthsCardView(userMonthPayed, containerMonthsPayed, true);
                                containerMonthsPayed.addView(cardView);
                            }
                        } else {
                            ButtonGroupUserMonthsPayed.setText("Show more");
                            containerMonthsPayed.removeAllViews();
                        }
                    }
                });

                ButtonGroupUserMonthsNotPayed.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        if (ButtonGroupUserMonthsNotPayed.getText().equals("Show more")) {
                            ButtonGroupUserMonthsNotPayed.setText("Show less");
                            // Iterate over the groupUsers' monthsPayed
                            for (String userMonthNotPayed : userMonthsNotPayed) {
                                MaterialCardView cardView = createMonthsCardView(userMonthNotPayed, containerMonthsNotPayed, false);
                                containerMonthsNotPayed.addView(cardView);
                            }
                        } else {
                            ButtonGroupUserMonthsNotPayed.setText("Show more");
                            containerMonthsNotPayed.removeAllViews();
                        }
                    }
                });
            }

            private ArrayList<String> calculateUserMonths(String currentMonth, String currentYear, String userStartMonth, String userStartYear) {
                ArrayList<String> userMonths = new ArrayList<>();

                // Parse the provided month and year strings
                int startYear = Integer.parseInt(userStartYear);
                int endYear = Integer.parseInt(currentYear);
                int startMonth = 0;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    startMonth = Month.valueOf(userStartMonth.toUpperCase()).getValue();
                }
                int endMonth = 0;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    endMonth = Month.valueOf(currentMonth.toUpperCase()).getValue();
                }

                // Create LocalDate objects for the start and end dates
                LocalDate startDate = null;
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    startDate = LocalDate.of(startYear, startMonth, 1);
                }
                LocalDate endDate = null;
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    endDate = LocalDate.of(endYear, endMonth, 1);
                }

                // Iterate over the months between the start and end dates
                YearMonth currentMonthYear = null;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    currentMonthYear = YearMonth.from(startDate);
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    while (!currentMonthYear.isAfter(YearMonth.from(endDate))) {
                        String monthYearString = currentMonthYear.format(MONTH_YEAR_FORMATTER);
                        userMonths.add(monthYearString);

                        // Move to the next month
                        currentMonthYear = currentMonthYear.plusMonths(1);
                    }
                }

                return userMonths;
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle any errors that occur during the database operation
            }
        });
    }

    /**
     * Paid months use the secondary container colors, unpaid months the error container colors.
     * Both come from the active theme, so they follow light/dark mode and dynamic color.
     */
    private MaterialCardView createMonthsCardView(String month, ViewGroup container, boolean paid) {
        LayoutInflater inflater = LayoutInflater.from(this);
        MaterialCardView cardView = (MaterialCardView) inflater.inflate(R.layout.cardview_user_months, container, false);
        TextView textViewUserMonths = cardView.findViewById(R.id.tv_user_month);
        textViewUserMonths.setText(month);

        int containerAttr = paid
                ? com.google.android.material.R.attr.colorSecondaryContainer
                : com.google.android.material.R.attr.colorErrorContainer;
        int onContainerAttr = paid
                ? com.google.android.material.R.attr.colorOnSecondaryContainer
                : com.google.android.material.R.attr.colorOnErrorContainer;
        cardView.setCardBackgroundColor(MaterialColors.getColor(cardView, containerAttr));
        textViewUserMonths.setTextColor(MaterialColors.getColor(cardView, onContainerAttr));

        return cardView;
    }

    private void actionBar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Enable the back button in the action bar
    }

    private String getCurrentMonth() {
        // Get the current month
        Calendar calendar = Calendar.getInstance();
        int month = calendar.get(Calendar.MONTH);

        // Create an array of month names
        String[] monthNames = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};

        // Return the current month name
        return monthNames[month];
    }

    private String getCurrentYear() {
        // Get the current year
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);

        // Return the current year as a string
        return String.valueOf(year);
    }

    private void showDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(GroupUserProfileActivity.this);
        builder.setTitle(R.string.dialog_add_payment_title);
        View view = LayoutInflater.from(GroupUserProfileActivity.this).inflate(R.layout.dialog_add_payment, null);
        builder.setView(view);

        EditText EditTextPayment = view.findViewById(R.id.et_payment);

        builder.setPositiveButton(R.string.add, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Integer payment = Integer.parseInt(EditTextPayment.getText().toString());
                Integer totalMoneyGiven = groupUser.getTotalMoneyGiven();

                totalMoneyGiven += payment;

                groupUser.setTotalMoneyGiven(totalMoneyGiven);

                // Update the totalMoneyGiven value in the Firebase Realtime Database
                DatabaseReference userRef = groupUsersRef.child(groupUserUid);
                userRef.child("totalMoneyGiven").setValue(totalMoneyGiven)
                        .addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                if (task.isSuccessful()) {
                                    // Update was successful
                                    Toast.makeText(GroupUserProfileActivity.this, "Payment added successfully", Toast.LENGTH_SHORT).show();

                                    // Refresh the activity
                                    recreate();
                                } else {
                                    // Update failed
                                    Toast.makeText(GroupUserProfileActivity.this, "Failed to add payment", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
            }
        });

        builder.setNegativeButton(R.string.cancel, null);

        builder.create().show();
    }
}