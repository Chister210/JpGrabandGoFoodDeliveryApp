package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.Store;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.List;

public class StoreListActivity extends AppCompatActivity implements StoreAdapter.OnStoreClickListener {
    private RecyclerView recyclerView;
    private StoreAdapter adapter;
    private List<Store> storeList = new ArrayList<>();
    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.student_activity_store_list);
        recyclerView = findViewById(R.id.storeRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StoreAdapter(storeList, this);
        recyclerView.setAdapter(adapter);
        firebaseService = new FirebaseService(this);

        // Check if there's a search query
        String searchQuery = getIntent().getStringExtra("search_query");
        if (searchQuery != null && !searchQuery.isEmpty()) {
            setTitle("Search Results for: " + searchQuery);
        } else {
            setTitle("All Stores");
        }

        loadStores();
    }

    private void loadStores() {
        String searchQuery = getIntent().getStringExtra("search_query");

        firebaseService.getStores(task -> {
            if (task.isSuccessful()) {
                storeList.clear();
                QuerySnapshot snapshot = task.getResult();
                for (DocumentSnapshot doc : snapshot) {
                    Store store = doc.toObject(Store.class);
                    if (store != null) {
                        store.setId(doc.getId());

                        // Filter stores based on search query if provided
                        if (searchQuery != null && !searchQuery.isEmpty()) {
                            if (store.getName().toLowerCase().contains(searchQuery.toLowerCase())) {
                                storeList.add(store);
                            }
                        } else {
                            // Add all stores if no search query
                            storeList.add(store);
                        }
                    }
                }

                if (storeList.isEmpty() && searchQuery != null) {
                    Toast.makeText(this, "No stores found for: " + searchQuery, Toast.LENGTH_SHORT).show();
                }

                adapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Failed to load stores", Toast.LENGTH_SHORT).show();
            }
        });
    }    @Override
    public void onStoreClick(Store store) {
        Intent intent = new Intent(this, MenuListActivity.class);
        intent.putExtra("storeId", store.getId());
        intent.putExtra("storeName", store.getName());
        startActivity(intent);
    }
}

