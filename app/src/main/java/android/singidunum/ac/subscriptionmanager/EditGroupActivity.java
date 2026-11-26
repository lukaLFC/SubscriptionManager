package android.singidunum.ac.subscriptionmanager;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputLayout;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;

public class EditGroupActivity extends AppCompatActivity {

    FirebaseDatabase db;
    DatabaseReference groupRef;
    Toolbar toolbar;
    EditText EditTextGroupName;
    EditText EditTextGroupAdmin;
    EditText EditTextGroupPrice;
    EditText EditTextGroupStartDate;
    TextInputLayout InputLayoutGroupStartDate;
    // Chosen start date (epoch millis, 00:00 UTC); null = not set
    Long groupStartDate;
    EditText EditTextGroupMaxPeople;
    Button ButtonAddUser;
    Button ButtonSave;
    Button ButtonCancel;
    String groupUid;
    String adminId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_group);

        initialisation();
        actionBar();
        onClickListeners();

        // Retrieve the group information from the intent extras
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            groupUid = extras.getString("uid");
            adminId = extras.getString("adminId");

            // Use the group UID to fetch additional information from the database
            retrieveGroupDetails(groupUid);
            retrieveGroupUserDetails(groupUid);
        }
    }

    private void initialisation() {
        db = FirebaseDatabase.getInstance("https://subscription-manager-507cb-default-rtdb.europe-west1.firebasedatabase.app/");
        toolbar = findViewById(R.id.toolbar_eg);
        EditTextGroupName = findViewById(R.id.et_group_name_eg);
        EditTextGroupAdmin = findViewById(R.id.et_group_admin_eg);
        EditTextGroupStartDate = findViewById(R.id.et_group_start_date_eg);
        InputLayoutGroupStartDate = findViewById(R.id.til_group_start_date_eg);
        EditTextGroupPrice = findViewById(R.id.et_group_price_eg);
        EditTextGroupMaxPeople = findViewById(R.id.et_group_max_people_eg);
        ButtonAddUser = findViewById(R.id.btn_add_user);
        ButtonSave = findViewById(R.id.btn_save_eg);
        ButtonCancel = findViewById(R.id.btn_cancel_eg);
    }

    public void actionBar(){
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(false); // enables the back button in the action bar
    }
    private void retrieveGroupDetails(String groupUid) {
        DatabaseReference groupRef = db.getReference("groups").child(groupUid);
        groupRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Retrieve the group details from the dataSnapshot
                Group group = dataSnapshot.getValue(Group.class);
                if (group != null) {
                        EditTextGroupName.setText(group.getGroupName());
                        group.migrateLegacyDates(dataSnapshot.getRef());
                        groupStartDate = group.resolveStartDate();
                        AppDates.attachPicker(EditGroupActivity.this, InputLayoutGroupStartDate, EditTextGroupStartDate,
                                groupStartDate, picked -> groupStartDate = picked);
                        fetchAdminDetails(group.getAdminId());
                        EditTextGroupPrice.setText(group.getPrice().toString());
                        EditTextGroupMaxPeople.setText(group.getMaxPeople().toString());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle any errors that occur during the database operation
            }
        });
    }

    private void fetchAdminDetails(String adminId) {
        DatabaseReference userRef = db.getReference("User").child(adminId);
        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                User adminUser = dataSnapshot.getValue(User.class);
                if (adminUser != null) {
                    EditTextGroupAdmin.setText(adminUser.getUserName());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle any errors that occur during the database operation
            }
        });
    }

    private void retrieveGroupUserDetails(String groupUid){
        // Check if the group has reached the maximum number of users
        DatabaseReference groupUsersRef = db.getReference("groupUsers").child(groupUid);
        groupUsersRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                int currentUsersCount = (int) dataSnapshot.getChildrenCount();
                int maxPeople = Integer.parseInt(EditTextGroupMaxPeople.getText().toString());

                // Show the "Add User" button if the maximum number of users has not been reached
                if (currentUsersCount < maxPeople) {
                    ButtonAddUser.setVisibility(View.VISIBLE);
                } else {
                    ButtonAddUser.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle any errors that occur during the database operation
            }
        });
    }

    public void onClickListeners(){
        ButtonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String groupUid = getIntent().getStringExtra("uid");
                groupRef = db.getReference("groups").child(groupUid);

                String groupName = EditTextGroupName.getText().toString();
                Integer groupMaxPeople;
                Integer groupPrice;

                HashMap Group = new HashMap();

                if(Integer.parseInt(String.valueOf(EditTextGroupMaxPeople.getText())) < 9){
                    groupMaxPeople = Integer.parseInt(String.valueOf(EditTextGroupMaxPeople.getText()));
                    groupPrice = Integer.parseInt(String.valueOf(EditTextGroupPrice.getText()));
                    Group.put("groupName", groupName);
                    Group.put("maxPeople", groupMaxPeople);
                    Group.put("price", groupPrice);
                    Group.put("groupStartDate", groupStartDate);
                    // Drop the old string fields if this record still has them
                    Group.put("groupStartYear", null);
                    Group.put("groupStartMonth", null);
                }else{
                    Toast.makeText(EditGroupActivity.this, "The maximum number of people is higher than 8!", Toast.LENGTH_LONG).show();
                }

                groupRef.updateChildren(Group).addOnCompleteListener(new OnCompleteListener() {
                    @Override
                    public void onComplete(@NonNull Task task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(EditGroupActivity.this, "Successfully updated", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(EditGroupActivity.this, ViewGroupActivity.class);
                            intent.putExtra("uid", groupUid); // Pass the group UID
                            intent.putExtra("adminId", adminId);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(EditGroupActivity.this, "Failed to update", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(EditGroupActivity.this, ViewGroupActivity.class);
                            intent.putExtra("uid", groupUid); // Pass the group UID
                            intent.putExtra("adminId", adminId);
                            startActivity(intent);
                            finish();
                        }
                    }
                });
            }
        });

        ButtonAddUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDialog();
            }
        });

        ButtonCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(EditGroupActivity.this, ViewGroupActivity.class);
                intent.putExtra("uid", groupUid); // Pass the group UID
                intent.putExtra("adminId", adminId);
                startActivity(intent);
                finish();
            }
        });
    }
    private void showDialog() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(EditGroupActivity.this);
        builder.setTitle(R.string.dialog_add_user_title);
        View view = LayoutInflater.from(EditGroupActivity.this).inflate(R.layout.dialog_add_user, null);
        builder.setView(view);

        EditText etUserName = view.findViewById(R.id.et_user_name);
        EditText etStartDate = view.findViewById(R.id.et_start_date);
        TextInputLayout tilUserName = view.findViewById(R.id.til_user_name);
        TextInputLayout tilStartDate = view.findViewById(R.id.til_start_date);

        // The start date is chosen with a date picker and defaults to today
        final long[] userStartDate = {AppDates.today()};
        AppDates.attachPicker(EditGroupActivity.this, tilStartDate, etStartDate,
                userStartDate[0], picked -> userStartDate[0] = picked);

        builder.setPositiveButton(R.string.add, null); // set below so the dialog stays open on invalid input
        builder.setNegativeButton(R.string.cancel, null);

        androidx.appcompat.app.AlertDialog dialog = builder.create();
        dialog.show();
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String userName = etUserName.getText().toString().trim();
            if (userName.isEmpty()) {
                tilUserName.setError(getString(R.string.error_name_required));
                return;
            }

            String groupUid = getIntent().getStringExtra("uid");
            DatabaseReference groupUsersRef = db.getReference("groupUsers").child(groupUid);

            // Push a new groupUser instance to generate a unique key
            DatabaseReference newGroupUserRef = groupUsersRef.push();
            String groupUserUid = newGroupUserRef.getKey();

            GroupUser groupUser = new GroupUser(userName, userStartDate[0], groupUserUid);

            newGroupUserRef.setValue(groupUser)
                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()) {
                                Toast.makeText(EditGroupActivity.this, "User added successfully", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(EditGroupActivity.this, "Failed to add user", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
            dialog.dismiss();
        });
    }
}