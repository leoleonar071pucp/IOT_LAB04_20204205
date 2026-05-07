package com.example.iotlab4.ui.recipe;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.iotlab4.R;
import com.example.iotlab4.model.Recipe;
import com.example.iotlab4.network.ApiCallback;
import com.example.iotlab4.network.ImageLoader;
import com.example.iotlab4.network.MealApi;

public class RecipeFragment extends Fragment {

    private EditText editIdMeal;
    private ProgressBar progressBar;
    private TextView textRecipeName;
    private TextView textRecipeCategory;
    private TextView textRecipeArea;
    private TextView textRecipeInstructions;
    private TextView textIngredient1;
    private TextView textIngredient2;
    private TextView textIngredient3;
    private ImageView imageRecipe;
    private MealApi mealApi;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recipe, container, false);
        editIdMeal = view.findViewById(R.id.editMealId);
        Button buttonBuscar = view.findViewById(R.id.buttonBuscarRecipe);
        progressBar = view.findViewById(R.id.progressRecipe);
        textRecipeName = view.findViewById(R.id.textRecipeName);
        textRecipeCategory = view.findViewById(R.id.textRecipeCategory);
        textRecipeArea = view.findViewById(R.id.textRecipeArea);
        textRecipeInstructions = view.findViewById(R.id.textRecipeInstructions);
        textIngredient1 = view.findViewById(R.id.textIngredient1);
        textIngredient2 = view.findViewById(R.id.textIngredient2);
        textIngredient3 = view.findViewById(R.id.textIngredient3);
        imageRecipe = view.findViewById(R.id.imageRecipe);
        mealApi = new MealApi();

        String idMeal = "";
        Bundle bundle = getArguments();
        if (bundle != null) {
            idMeal = RecipeFragmentArgs.fromBundle(bundle).getMealId();
        }
        if (idMeal != null && !idMeal.isEmpty()) {
            editIdMeal.setText(idMeal);
            cargarReceta(idMeal);
        }

        buttonBuscar.setOnClickListener(v -> {
            String id = editIdMeal.getText().toString().trim();
            if (id.isEmpty()) {
                Toast.makeText(requireContext(), "Ingresa un ID", Toast.LENGTH_SHORT).show();
            } else {
                cargarReceta(id);
            }
        });

        return view;
    }

    private void cargarReceta(String id) {
        progressBar.setVisibility(View.VISIBLE);
        mealApi.getRecipeById(id, new ApiCallback<Recipe>() {
            @Override
            public void onSuccess(Recipe data) {
                progressBar.setVisibility(View.GONE);
                mostrarReceta(data);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void mostrarReceta(Recipe recipe) {
        textRecipeName.setText(recipe.getStrMeal());
        textRecipeCategory.setText("Categoría: " + recipe.getStrCategory());
        textRecipeArea.setText("Origen: " + recipe.getStrArea());
        textRecipeInstructions.setText(recipe.getStrInstructions());
        textIngredient1.setText(recipe.getIngredient1());
        textIngredient2.setText(recipe.getIngredient2());
        textIngredient3.setText(recipe.getIngredient3());
        ImageLoader.load(imageRecipe, recipe.getStrMealThumb());
    }
}
