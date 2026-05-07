package com.example.iotlab4.ui.categories;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.iotlab4.R;
import com.example.iotlab4.adapter.CategoryAdapter;
import com.example.iotlab4.network.MealApi;

public class CategoriesFragment extends Fragment {

    private MealApi mealApi;
    private ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_categories, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerCategories);
        progressBar = view.findViewById(R.id.progressCategories);
        mealApi = new MealApi();

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        CategoryAdapter adapter = new CategoryAdapter(category -> {
            NavController navController = NavHostFragment.findNavController(CategoriesFragment.this);
            CategoriesFragmentDirections.ActionCategoriesFragmentToMealsFragment action =
                    CategoriesFragmentDirections.actionCategoriesFragmentToMealsFragment();
            action.setCategoryName(category.getStrCategory());
            navController.navigate(action);
        });
        recyclerView.setAdapter(adapter);

        cargarCategorias(adapter);
        return view;
    }

    private void cargarCategorias(CategoryAdapter adapter) {
        progressBar.setVisibility(View.VISIBLE);
        mealApi.getCategories(new com.example.iotlab4.network.ApiCallback<java.util.List<com.example.iotlab4.model.Category>>() {
            @Override
            public void onSuccess(java.util.List<com.example.iotlab4.model.Category> data) {
                progressBar.setVisibility(View.GONE);
                adapter.setCategoryList(data);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
