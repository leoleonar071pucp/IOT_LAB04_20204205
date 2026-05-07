package com.example.iotlab4;

import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class AppActivity extends AppCompatActivity {

    private NavController navController;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.navHostFragment);
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            navController.addOnDestinationChangedListener(this::actualizarSeleccionMenu);
            bottomNavigationView.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (navController.getCurrentDestination() != null && navController.getCurrentDestination().getId() == itemId) {
                    return true;
                }
                NavOptions navOptions = new NavOptions.Builder()
                        .setLaunchSingleTop(true)
                        .setPopUpTo(navController.getGraph().getStartDestinationId(), false)
                        .build();
                if (itemId == R.id.categoriesFragment || itemId == R.id.mealsFragment || itemId == R.id.recipeFragment) {
                    navController.navigate(itemId, null, navOptions);
                    return true;
                }
                return false;
            });
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finish();
            }
        });
    }

    private void actualizarSeleccionMenu(@NonNull NavController controller, @NonNull NavDestination destination, Bundle arguments) {
        int id = destination.getId();
        if (id == R.id.categoriesFragment || id == R.id.mealsFragment || id == R.id.recipeFragment) {
            if (bottomNavigationView.getMenu().findItem(id) != null) {
                bottomNavigationView.getMenu().findItem(id).setChecked(true);
            }
        }
    }
}
