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
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import java.util.HashMap;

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
                        String profileImageUrl = dataSnapshot.child("profileImageUrl").getValue(String.class);
                        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                            Picasso.get()
                                    .load(profileImageUrl)
                                    .placeholder(R.drawable.ic_avatar_placeholder)
                                    .error(R.drawable.ic_avatar_placeholder)
                                    .fit()
                                    .centerCrop()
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
    }
    public void onClickListeners(){
        ButtonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String firstName = EditTextFirstName.getText().toString();
                String lastName = EditTextLastName.getText().toString();

                HashMap User = new HashMap();
                User.put("firstName", firstName);
                User.put("lastName", lastName);

                reference.updateChildren(User).addOnCompleteListener(new OnCompleteListener() {
                    @Override
                    public void onComplete(@NonNull Task task) {
                        if (task.isSuccessful()) {
                            // Upload first; uploadImage() closes the screen when it is done
                            uploadImage();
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
            Picasso.get().load(imageUri).fit().centerCrop().into(ImageViewProfileImage);
        }
    }

    /**
     * Uploads the picked image, then saves its URL. The screen only closes once both succeed:
     * closing earlier can revoke access to the picked file and make the upload fail.
     */
    private void uploadImage() {
        if (imageUri == null || currentUser == null) {
            finish();
            return;
        }
        // One file per user, so a new photo replaces the old one instead of piling up.
        StorageReference imageRef = FirebaseStorage.getInstance().getReference()
                .child("profile_images/" + currentUser.getUid() + ".jpg");

        String mimeType = getContentResolver().getType(imageUri);
        StorageMetadata metadata = new StorageMetadata.Builder()
                .setContentType(mimeType != null ? mimeType : "image/jpeg")
                .build();

        imageRef.putFile(imageUri, metadata)
                .continueWithTask(task -> {
                    if (!task.isSuccessful()) {
                        throw task.getException();
                    }
                    return imageRef.getDownloadUrl();
                })
                .addOnSuccessListener(uri -> reference.child("profileImageUrl").setValue(uri.toString())
                        .addOnSuccessListener(unused -> finish())
                        .addOnFailureListener(e -> showUploadError("Image uploaded, but saving it failed", e)))
                .addOnFailureListener(e -> showUploadError("Image upload failed", e));
    }

    private void showUploadError(String prefix, Exception e) {
        // Include Firebase's own message so the cause (e.g. storage rules) is visible
        String detail = e != null && e.getMessage() != null ? e.getMessage() : "unknown error";
        Toast.makeText(EditAccount.this, prefix + ": " + detail, Toast.LENGTH_LONG).show();
    }
}
