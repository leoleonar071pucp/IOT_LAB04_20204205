package com.example.iotlab4.ui.meals;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.iotlab4.R;
import com.example.iotlab4.adapter.MealAdapter;
import com.example.iotlab4.model.Recipe;
import com.example.iotlab4.network.ApiCallback;
import com.example.iotlab4.network.MealApi;

import java.util.List;

public class MealsFragment extends Fragment implements SensorEventListener {

    private MealApi mealApi;
    private MealAdapter mealAdapter;
    private EditText editIngredient;
    private TextView textTitleMeals;
    private ProgressBar progressBar;
    private SensorManager sensorManager;
    private Sensor accelerometer;
    private float lastAcceleration;
    private float currentAcceleration;
    private float shakeValue;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_meals, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.recyclerMeals);
        editIngredient = view.findViewById(R.id.editIngredient);
        Button buttonBuscar = view.findViewById(R.id.buttonBuscarIngredient);
        textTitleMeals = view.findViewById(R.id.textTitleMeals);
        progressBar = view.findViewById(R.id.progressMeals);

        mealApi = new MealApi();
        mealAdapter = new MealAdapter(meal -> {
            NavController navController = NavHostFragment.findNavController(MealsFragment.this);
            MealsFragmentDirections.ActionMealsFragmentToRecipeFragment action =
                    MealsFragmentDirections.actionMealsFragmentToRecipeFragment();
            action.setMealId(meal.getIdMeal());
            navController.navigate(action);
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(mealAdapter);

        sensorManager = (SensorManager) requireActivity().getSystemService(android.content.Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
        currentAcceleration = SensorManager.GRAVITY_EARTH;
        lastAcceleration = SensorManager.GRAVITY_EARTH;
        shakeValue = 0.00f;

        String category = "";
        Bundle bundle = getArguments();
        if (bundle != null) {
            category = MealsFragmentArgs.fromBundle(bundle).getCategoryName();
        }
        if (category != null && !category.isEmpty()) {
            textTitleMeals.setText("Platos de " + category);
            editIngredient.setText("");
            cargarMealsPorCategoria(category);
        } else {
            textTitleMeals.setText("Buscar por ingrediente");
        }

        buttonBuscar.setOnClickListener(v -> {
            String ingredient = editIngredient.getText().toString().trim();
            if (ingredient.isEmpty()) {
                Toast.makeText(requireContext(), "Ingresa un ingrediente", Toast.LENGTH_SHORT).show();
            } else {
                textTitleMeals.setText("Resultados para " + ingredient);
                cargarMealsPorIngrediente(ingredient);
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    private void cargarMealsPorCategoria(String category) {
        progressBar.setVisibility(View.VISIBLE);
        mealApi.getMealsByCategory(category, new ApiCallback<List<com.example.iotlab4.model.Meal>>() {
            @Override
            public void onSuccess(List<com.example.iotlab4.model.Meal> data) {
                progressBar.setVisibility(View.GONE);
                mealAdapter.setMealList(data);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarMealsPorIngrediente(String ingredient) {
        progressBar.setVisibility(View.VISIBLE);
        mealApi.getMealsByIngredient(ingredient, new ApiCallback<List<com.example.iotlab4.model.Meal>>() {
            @Override
            public void onSuccess(List<com.example.iotlab4.model.Meal> data) {
                progressBar.setVisibility(View.GONE);
                mealAdapter.setMealList(data);
                if (data.isEmpty()) {
                    Toast.makeText(requireContext(), "No se encontraron platos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void cargarRecetaAleatoria() {
        progressBar.setVisibility(View.VISIBLE);
        mealApi.getRandomRecipe(new ApiCallback<Recipe>() {
            @Override
            public void onSuccess(Recipe data) {
                progressBar.setVisibility(View.GONE);
                NavController navController = NavHostFragment.findNavController(MealsFragment.this);
                MealsFragmentDirections.ActionMealsFragmentToRecipeFragment action =
                        MealsFragmentDirections.actionMealsFragmentToRecipeFragment();
                action.setMealId(data.getIdMeal());
                navController.navigate(action);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            lastAcceleration = currentAcceleration;
            currentAcceleration = (float) Math.sqrt((x * x) + (y * y) + (z * z));
            float delta = currentAcceleration - lastAcceleration;
            shakeValue = shakeValue * 0.9f + delta;
            if (shakeValue > 4) {
                shakeValue = 0;
                cargarRecetaAleatoria();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }
}
