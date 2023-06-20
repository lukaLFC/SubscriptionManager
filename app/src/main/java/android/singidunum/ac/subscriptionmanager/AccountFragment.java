package android.singidunum.ac.subscriptionmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

public class AccountFragment extends Fragment {

    ImageView imageViewProfileImage;
    TextView textViewHelloMessage;
    TextView textViewAccountName;
    TextView textViewAccountSurname;
    TextView textViewAccountUsername;
    TextView textViewAccountEmail;
    Button buttonLogOut;
    ImageButton imageButtonEditAccount;
    FirebaseAuth mAuth;
    FirebaseUser currentUser;
    FirebaseDatabase db;
    DatabaseReference reference;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account, container, false);

        initialisation(view);
        onClickListeners();
        retrieveDataForUser();
        return view;
    }

    public void initialisation(View view) {
        textViewHelloMessage = view.findViewById(R.id.tv_hello_message);
        textViewAccountName = view.findViewById(R.id.tv_account_name);
        textViewAccountSurname = view.findViewById(R.id.tv_account_surname);
        textViewAccountUsername = view.findViewById(R.id.tv_account_username);
        textViewAccountEmail = view.findViewById(R.id.tv_account_email);
        buttonLogOut = view.findViewById(R.id.btn_logout);
        imageButtonEditAccount = view.findViewById(R.id.ib_edit_account);
        imageViewProfileImage = view.findViewById(R.id.img_profile_image);
    }
    public void onClickListeners(){
        buttonLogOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(getActivity(), Login.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });

        imageButtonEditAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), EditAccount.class);
                startActivity(intent);
            }
        });
    }
    private void retrieveDataForUser() {
        db = FirebaseDatabase.getInstance("https://subscription-manager-507cb-default-rtdb.europe-west1.firebasedatabase.app/");
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        String uid = currentUser.getUid();
        reference = db.getReference("User").child(uid);

        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Retrieve the firstName value from the dataSnapshot
                    String firstName = dataSnapshot.child("firstName").getValue(String.class);
                    String lastName = dataSnapshot.child("lastName").getValue(String.class);
                    String username = dataSnapshot.child("userName").getValue(String.class);
                    String email = dataSnapshot.child("email").getValue(String.class);
                    String greeting = "Hello, " + username + "!";

                    if (firstName != null && lastName != null && username != null && email != null) {
                        // Update the TextView with the retrieved firstName
                        textViewHelloMessage.setText(greeting);
                        textViewAccountName.setText(firstName);
                        textViewAccountSurname.setText(lastName);
                        textViewAccountUsername.setText(username);
                        textViewAccountEmail.setText(email);
                    }

                    // Check if the user has a profile image URL
                    if (!dataSnapshot.child("profileImageUrl").getValue(String.class).isEmpty()) {
                        String profileImageUrl = dataSnapshot.child("profileImageUrl").getValue(String.class);
                        // Load the image using Picasso
                        Picasso.get()
                                .load(profileImageUrl)
                                .into(imageViewProfileImage);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle database error
            }
        });

        /*
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Check if the data snapshot exists and contains data
                if (dataSnapshot.exists()) {
                    // Retrieve the user object from the dataSnapshot
                    User user = dataSnapshot.getValue(User.class); // ovaj deo je loš
                    if (user != null) {
                        // Access the user data and update the TextViews
                        String firstName = user.getFirstName();
                        String lastName = user.getLastName();
                        String username = user.getUserName();
                        String email = user.getEmail();
                        String greeting = "Hello, " + username + "!";

                        textViewHelloMessage.setText(greeting);
                        textViewAccountName.setText(firstName);
                        textViewAccountSurname.setText(lastName);
                        textViewAccountUsername.setText(username);
                        textViewAccountEmail.setText(email);

                        // Check if the user has a profile image URL
                        if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
                            String profileImageUrl = user.getProfileImageUrl();
                            // Load the image using Picasso
                            Picasso.get()
                                    .load(profileImageUrl)
                                    .into(imageViewProfileImage);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle database error
            }
        });
    */
    }
}