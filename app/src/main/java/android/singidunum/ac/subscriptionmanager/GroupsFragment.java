package android.singidunum.ac.subscriptionmanager;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class GroupsFragment extends Fragment {

    ExtendedFloatingActionButton buttonAddGroup;
    AlertDialog dialog;
    LinearLayout layout;
    FirebaseAuth mAuth;
    FirebaseUser currentUser;
    FirebaseDatabase db;
    DatabaseReference userReference;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_groups, container, false);

        initialisation(view);
        loadUserGroups();
        onClickListeners();
        buildDialog();

        return view;
    }

    private void initialisation(View view) {
        buttonAddGroup = view.findViewById(R.id.btn_add_group);
        layout = view.findViewById(R.id.container);
        db = FirebaseDatabase.getInstance("https://subscription-manager-507cb-default-rtdb.europe-west1.firebasedatabase.app/");
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        String uid = currentUser.getUid();
        userReference = db.getReference("User").child(uid);
    }
    public void loadUserGroups(){
        DatabaseReference groupsReference = db.getReference("groups");
        Query userGroupsQuery = groupsReference.orderByChild("adminId").equalTo(currentUser.getUid());
        userGroupsQuery.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Clear existing card views
                layout.removeAllViews();

                // Iterate over the retrieved groups and create card views dynamically
                for (DataSnapshot groupSnapshot : dataSnapshot.getChildren()) {
                    Group group = groupSnapshot.getValue(Group.class);
                    if (group != null) {
                        // Upgrade old month/year strings to a real date (no-op once migrated)
                        group.migrateLegacyDates(groupSnapshot.getRef());
                        createCardView(group);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            // Handle the error, if needed
            }
        });
    }

    private void createCardView(Group group) {
        // Inflate the card view layout
        View cardView = getLayoutInflater().inflate(R.layout.cardview, layout, false);

        // Set the group name on the card view
        TextView groupName = cardView.findViewById(R.id.tv_group_name);
        groupName.setText(group.getGroupName());

        // Set an OnClickListener for the card view
        cardView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start the ViewGroupActivity and pass the group information
                Intent intent = new Intent(getContext(), ViewGroupActivity.class);
                intent.putExtra("uid", group.getUid()); // Pass the group UID
                intent.putExtra("adminId", group.getAdminId());
                startActivity(intent);
            }
        });

        // Add the card view to the layout
        layout.addView(cardView);
    }
    private void onClickListeners() {
        buttonAddGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.show();
            }
        });
    }
    private void buildDialog(){
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_add_group, null);

        EditText editGroupName = view.findViewById(R.id.et_group_name);

        builder.setView(view);
        builder.setTitle(R.string.dialog_add_group_title)
                .setPositiveButton(R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        addCard(editGroupName.getText().toString());
                    }
                })
                .setNegativeButton(R.string.cancel, null);
        dialog = builder.create();
    }
    void addCard(String name) {
        View view = getLayoutInflater().inflate(R.layout.cardview, layout, false);
        TextView groupName = view.findViewById(R.id.tv_group_name);

        groupName.setText(name);

        if (currentUser != null) {
            // Generate a new group ID
            String groupId = db.getReference("groups").push().getKey();

            // Create a new group entry with the group name and admin ID
            Group group = new Group(groupId, name, currentUser.getUid(), true);
            DatabaseReference groupRef = db.getReference("groups").child(groupId);
            groupRef.setValue(group);

            // Add the group ID to the user's groupIds list
            userReference.child("groupIds").push().setValue(groupId);
        }

        layout.addView(view);
    }
}