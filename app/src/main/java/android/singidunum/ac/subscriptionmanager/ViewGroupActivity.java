package android.singidunum.ac.subscriptionmanager;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ViewGroupActivity extends AppCompatActivity {

    Toolbar toolbar;
    TextView TextViewGroupAdmin;
    TextView TextViewGroupStartDate;
    TextView TextViewGroupPrice;
    TextView TextViewMaxPeople;
    FirebaseDatabase db;
    FirebaseAuth mAuth;
    FirebaseUser currentUser;
    String groupUid;
    String adminId;
    private ViewGroup container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_group);

        initialisation();
        actionBar();

        // Retrieve the group information from the intent extras
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            groupUid = extras.getString("uid");
            adminId = extras.getString("adminId");

            // Use the group UID to fetch additional information from the database
            retrieveGroupDetails(groupUid);
        }
    }
    private void initialisation() {
        toolbar = findViewById(R.id.tb_group);
        TextViewGroupAdmin = findViewById(R.id.tv_group_admin);
        TextViewGroupStartDate = findViewById(R.id.tv_group_start_date);
        TextViewGroupPrice = findViewById(R.id.tv_group_price);
        TextViewMaxPeople = findViewById(R.id.tv_max_people);
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        db = FirebaseDatabase.getInstance("https://subscription-manager-507cb-default-rtdb.europe-west1.firebasedatabase.app/");
        container = findViewById(R.id.people_container);
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_group, menu);
        MenuItem editMenuItem = menu.findItem(R.id.menu_edit);
        MenuItem deleteMenuItem = menu.findItem(R.id.menu_delete);
        MenuItem leaveMenuItem = menu.findItem(R.id.menu_leave);

        String adminId = getIntent().getStringExtra("adminId");
        String currentUserId = currentUser.getUid();

        if (adminId != null && adminId.equals(currentUserId)) {
            editMenuItem.setVisible(true);
            deleteMenuItem.setVisible(true);
            leaveMenuItem.setVisible(false);
        } else {
            editMenuItem.setVisible(false);
            deleteMenuItem.setVisible(false);
            leaveMenuItem.setVisible(true);
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Handle the back button press
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.menu_edit) {
            Intent intent = new Intent(getApplicationContext(), EditGroupActivity.class);
            intent.putExtra("uid", groupUid); // Pass the group UID
            intent.putExtra("adminId", adminId); // Pass the group UID
            startActivity(intent);
            finish();
            return true;
        }else if (item.getItemId() == R.id.menu_delete) {
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
            builder.setTitle(R.string.dialog_delete_group_title);
            builder.setMessage(R.string.dialog_delete_group_message);
            builder.setPositiveButton(R.string.delete, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    // User confirmed the deletion, proceed with deleting the group
                    deleteGroup(groupUid);
                }
            });
            builder.setNegativeButton(R.string.cancel, null);
            builder.show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void deleteGroup(String groupUid) {
        // Remove the group from the database
        DatabaseReference groupRef = db.getReference("groups").child(groupUid);
        DatabaseReference groupUserRef = db.getReference("groupUsers").child(groupUid);
        groupUserRef.removeValue();
        groupRef.removeValue(new DatabaseReference.CompletionListener() {
            @Override
            public void onComplete(@Nullable DatabaseError error, @NonNull DatabaseReference ref) {
                if (error == null) {
                    // The group is gone; now remove the references that point to it
                    removeGroupReference(getIntent().getStringExtra("adminId"), groupUid);
                    Toast.makeText(ViewGroupActivity.this, "Group deleted successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(ViewGroupActivity.this, "Failed to delete group", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    /**
     * Groups are listed under User/{uid}/groupIds as push-key -> groupId. Those keys are random,
     * so find the entry whose value is this group and remove it.
     */
    private void removeGroupReference(@Nullable String userUid, String groupUid) {
        if (userUid == null || userUid.isEmpty()) return;
        db.getReference("User").child(userUid).child("groupIds")
                .orderByValue()
                .equalTo(groupUid)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot entry : snapshot.getChildren()) {
                            entry.getRef().removeValue();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Nothing to show the user: the group itself is already deleted
                    }
                });
    }
    private void actionBar() {
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Enable the back button in the action bar
    }

    private void retrieveGroupDetails(String groupUid) {
        DatabaseReference groupRef = db.getReference("groups").child(groupUid);
        groupRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Retrieve the group details from the dataSnapshot
                Group group = dataSnapshot.getValue(Group.class);
                if (group != null) {
                    toolbar.setTitle(group.getGroupName());
                    group.migrateLegacyDates(dataSnapshot.getRef());
                    Long startDate = group.resolveStartDate();
                    TextViewGroupStartDate.setText(startDate != null ? AppDates.format(startDate) : getString(R.string.not_set));
                    if(group.getPrice() != null)
                        TextViewGroupPrice.setText(group.getPrice().toString() + " din");
                    if(group.getMaxPeople() != null)
                        TextViewMaxPeople.setText(group.getMaxPeople().toString());

                    getCurrentGroupUsers(groupUid);

                    // Fetch the admin's user details using adminId
                    String adminId = group.getAdminId();
                    fetchAdminDetails(adminId);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle any errors that occur during the database operation
            }
        });
    }

    private void getCurrentGroupUsers(String groupUid) {
        DatabaseReference groupUserRef = db.getReference("groupUsers").child(groupUid);

        groupUserRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Retrieve the groupUser details from the dataSnapshot
                List<GroupUser> groupUsers = new ArrayList<>();

                if(dataSnapshot.exists()){
                    // Iterate over the children of the dataSnapshot to retrieve each GroupUser object
                    for (DataSnapshot childSnapshot : dataSnapshot.getChildren()) {
                        GroupUser groupUser = childSnapshot.getValue(GroupUser.class);
                        if (groupUser != null) {
                            groupUser.migrateLegacyDates(childSnapshot.getRef());
                            groupUsers.add(groupUser);
                        }
                    }
                }

                // Clear the container before adding the CardViews
                container.removeAllViews();

                // Iterate over the groupUsers list and create a CardView for each user
                for (GroupUser user : groupUsers) {
                    MaterialCardView cardView = createCardView(user.getName(), user.getUid());
                    container.addView(cardView);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle any errors that occur during the database operation
            }
        });
    }

    private MaterialCardView createCardView(String userName, String groupUserUid) {
        // Create a new CardView
        LayoutInflater inflater = LayoutInflater.from(this);
        MaterialCardView cardView = (MaterialCardView) inflater.inflate(R.layout.cardview_user, container, false);

        TextView textViewUserName = cardView.findViewById(R.id.tv_user_name);
        textViewUserName.setText(userName);

        // Set OnClickListener for the CardView
        cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String currentUserId = currentUser.getUid();

                if (adminId != null && adminId.equals(currentUserId)) {
                    Intent intent = new Intent(ViewGroupActivity.this, GroupUserProfileActivity.class);
                    intent.putExtra("groupUid", groupUid); // Pass the group UID
                    intent.putExtra("adminId", adminId);
                    intent.putExtra("groupUserUid", groupUserUid);
                    startActivity(intent);
                } else {
                    // if a user who isn't an admin has access to this group
                }
            }
        });

        return cardView;
    }

    private void fetchAdminDetails(String adminId) {
        DatabaseReference userRef = db.getReference("User").child(adminId);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                User adminUser = dataSnapshot.getValue(User.class);
                if (adminUser != null) {
                    TextViewGroupAdmin.setText(adminUser.getUserName());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle any errors that occur during the database operation
            }
        });
    }
}