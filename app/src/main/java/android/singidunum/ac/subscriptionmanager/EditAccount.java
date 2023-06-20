package android.singidunum.ac.subscriptionmanager;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.squareup.picasso.Picasso;

import java.util.HashMap;
import java.util.UUID;

public class EditAccount extends AppCompatActivity {
    Toolbar toolbar;
    FirebaseAuth mAuth;
    FirebaseUser currentUser;
    FirebaseDatabase db;
    DatabaseReference reference;
    TextInputEditText EditTextFirstName;
    TextInputEditText EditTextLastName;
    TextInputEditText EditTextUsername;
    TextInputEditText EditTextEmail;
    ImageView ImageViewProfileImage;
    Button ButtonSave;
    Button ButtonCancel;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_account);
        initialisation();
        actionBar();
        getUserDetails();
        onClickListeners();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Handle the back button press
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    public void initialisation(){
        toolbar = findViewById(R.id.toolbar);
        db = FirebaseDatabase.getInstance("https://subscription-manager-507cb-default-rtdb.europe-west1.firebasedatabase.app/");
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        String uid = currentUser.getUid();
        reference = db.getReference("User").child(uid);
        EditTextFirstName = findViewById(R.id.et_name);
        EditTextLastName = findViewById(R.id.et_surname);
        EditTextUsername = findViewById(R.id.et_username);
        EditTextEmail = findViewById(R.id.et_email);
        ImageViewProfileImage = findViewById(R.id.img_profile_image);
        ButtonSave = findViewById(R.id.btn_save);
        ButtonCancel = findViewById(R.id.btn_cancel);
    }
    public void actionBar(){
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Enable the back button in the action bar
    }

    public void getUserDetails(){
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Retrieve the firstName value from the dataSnapshot
                    String firstName = dataSnapshot.child("firstName").getValue(String.class);
                    String lastName = dataSnapshot.child("lastName").getValue(String.class);
                    String username = dataSnapshot.child("userName").getValue(String.class);
                    String email = dataSnapshot.child("email").getValue(String.class);

                    if (firstName != null && lastName != null && username != null && email != null) {
                        // Update the TextView with the retrieved firstName
                        EditTextFirstName.setText(firstName);
                        EditTextLastName.setText(lastName);
                        EditTextUsername.setText(username);
                        EditTextEmail.setText(email);

                        // Check if the user has a profile image URL
                        if (!dataSnapshot.child("profileImageUrl").getValue(String.class).isEmpty()) {
                            String profileImageUrl = dataSnapshot.child("profileImageUrl").getValue(String.class);
                            // Load the image using Picasso
                            Picasso.get()
                                    .load(profileImageUrl)
                                    .into(ImageViewProfileImage);
                        }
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
                    User user = dataSnapshot.getValue(User.class); // Ovaj deo je loš
                    if (user != null) {
                        // Access the user data and update the TextViews
                        String firstName = user.getFirstName();
                        String lastName = user.getLastName();
                        String username = user.getUserName();
                        String email = user.getEmail();

                        EditTextFirstName.setText(firstName);
                        EditTextLastName.setText(lastName);
                        EditTextUsername.setText(username);
                        EditTextEmail.setText(email);

                        // Check if the user has a profile image URL
                        if (user.getProfileImageUrl() != null && !user.getProfileImageUrl().isEmpty()) {
                            String profileImageUrl = user.getProfileImageUrl();
                            // Load the image using Picasso
                            Picasso.get()
                                    .load(profileImageUrl)
                                    .into(ImageViewProfileImage);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        */
    }
    public void onClickListeners(){
        ButtonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String firstName = EditTextFirstName.getText().toString();
                String lastName = EditTextLastName.getText().toString();
                String username = EditTextUsername.getText().toString();

                HashMap User = new HashMap();
                User.put("firstName", firstName);
                User.put("lastName", lastName);
                User.put("userName", username);

                reference.updateChildren(User).addOnCompleteListener(new OnCompleteListener() {
                    @Override
                    public void onComplete(@NonNull Task task) {
                        if (task.isSuccessful()) {
                            uploadImage();
                            finish();
                            Toast.makeText(EditAccount.this, "Successfully updated", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(EditAccount.this, "Failed to update", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });

        ButtonCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ImageViewProfileImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImagePicker();
            }
        });
    }

    private void openImagePicker() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Image"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            Picasso.get().load(imageUri).into(ImageViewProfileImage);
        }
    }

    private void uploadImage() {
        if (imageUri != null) {
            // Get a reference to the Firebase Storage
            StorageReference storageRef = FirebaseStorage.getInstance().getReference();

            // Create a unique filename for the image
            String filename = UUID.randomUUID().toString();

            // Create a reference to the image file in Firebase Storage
            StorageReference imageRef = storageRef.child("profile_images/" + filename);

            // Upload the image file to Firebase Storage
            imageRef.putFile(imageUri)
                    .addOnSuccessListener(new OnSuccessListener<UploadTask.TaskSnapshot>() {
                        @Override
                        public void onSuccess(UploadTask.TaskSnapshot taskSnapshot) {
                            // Get the download URL of the uploaded image
                            imageRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                                @Override
                                public void onSuccess(Uri uri) {
                                    String imageUrl = uri.toString();

                                    // Update the profileImageUrl property in the User object
                                    HashMap<String, Object> userMap = new HashMap<>();
                                    userMap.put("profileImageUrl", imageUrl);

                                    reference.updateChildren(userMap)
                                            .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                @Override
                                                public void onComplete(@NonNull Task<Void> task) {
                                                    if (task.isSuccessful()) {
                                                        Toast.makeText(EditAccount.this, "Profile image uploaded and saved", Toast.LENGTH_SHORT).show();
                                                    } else {
                                                        Toast.makeText(EditAccount.this, "Failed to upload profile image", Toast.LENGTH_SHORT).show();
                                                    }
                                                }
                                            });
                                }
                            });
                        }
                    })
                    .addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception e) {
                            Toast.makeText(EditAccount.this, "Failed to upload profile image", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }
}