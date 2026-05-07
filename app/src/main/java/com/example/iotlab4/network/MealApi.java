package com.example.iotlab4.network;

import android.os.Handler;
import android.os.Looper;

import com.example.iotlab4.model.Category;
import com.example.iotlab4.model.Meal;
import com.example.iotlab4.model.Recipe;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MealApi {

    private static final String BASE_URL = "https://www.themealdb.com/api/json/v1/1/";
    private final ExecutorService executorService = Executors.newFixedThreadPool(3);
    private final Handler handler = new Handler(Looper.getMainLooper());

    public void getCategories(ApiCallback<List<Category>> callback) {
        ejecutarLista(BASE_URL + "categories.php", callback, "categories");
    }

    public void getMealsByCategory(String category, ApiCallback<List<Meal>> callback) {
        String url = BASE_URL + "filter.php?c=" + encode(category);
        ejecutarMeals(url, callback);
    }

    public void getMealsByIngredient(String ingredient, ApiCallback<List<Meal>> callback) {
        String url = BASE_URL + "filter.php?i=" + encode(ingredient);
        ejecutarMeals(url, callback);
    }

    public void getRecipeById(String idMeal, ApiCallback<Recipe> callback) {
        String url = BASE_URL + "lookup.php?i=" + encode(idMeal);
        ejecutarRecipe(url, callback);
    }

    public void getRandomRecipe(ApiCallback<Recipe> callback) {
        ejecutarRecipe(BASE_URL + "random.php", callback);
    }

    private void ejecutarLista(String url, ApiCallback<List<Category>> callback, String key) {
        executorService.execute(() -> {
            try {
                JSONObject jsonObject = new JSONObject(getResponse(url));
                JSONArray jsonArray = jsonObject.getJSONArray(key);
                List<Category> categories = new ArrayList<>();
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject item = jsonArray.getJSONObject(i);
                    categories.add(new Category(
                            item.optString("idCategory"),
                            item.optString("strCategory"),
                            item.optString("strCategoryThumb")
                    ));
                }
                handler.post(() -> callback.onSuccess(categories));
            } catch (Exception e) {
                handler.post(() -> callback.onError("No se pudieron cargar las categorías"));
            }
        });
    }

    private void ejecutarMeals(String url, ApiCallback<List<Meal>> callback) {
        executorService.execute(() -> {
            try {
                JSONObject jsonObject = new JSONObject(getResponse(url));
                JSONArray jsonArray = jsonObject.optJSONArray("meals");
                List<Meal> meals = new ArrayList<>();
                if (jsonArray != null) {
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject item = jsonArray.getJSONObject(i);
                        meals.add(new Meal(
                                item.optString("idMeal"),
                                item.optString("strMeal"),
                                item.optString("strMealThumb")
                        ));
                    }
                }
                handler.post(() -> callback.onSuccess(meals));
            } catch (Exception e) {
                handler.post(() -> callback.onError("No se pudieron cargar los platos"));
            }
        });
    }

    private void ejecutarRecipe(String url, ApiCallback<Recipe> callback) {
        executorService.execute(() -> {
            try {
                JSONObject jsonObject = new JSONObject(getResponse(url));
                JSONArray jsonArray = jsonObject.optJSONArray("meals");
                if (jsonArray == null || jsonArray.length() == 0) {
                    handler.post(() -> callback.onError("No se encontró la receta"));
                    return;
                }
                JSONObject item = jsonArray.getJSONObject(0);
                Recipe recipe = new Recipe(
                        item.optString("idMeal"),
                        item.optString("strMeal"),
                        item.optString("strCategory"),
                        item.optString("strArea"),
                        item.optString("strInstructions"),
                        item.optString("strMealThumb"),
                        unirIngrediente(item.optString("strIngredient1"), item.optString("strMeasure1")),
                        unirIngrediente(item.optString("strIngredient2"), item.optString("strMeasure2")),
                        unirIngrediente(item.optString("strIngredient3"), item.optString("strMeasure3"))
                );
                handler.post(() -> callback.onSuccess(recipe));
            } catch (Exception e) {
                handler.post(() -> callback.onError("No se pudo cargar la receta"));
            }
        });
    }

    private String unirIngrediente(String ingredient, String measure) {
        String ingredienteLimpio = ingredient == null ? "" : ingredient.trim();
        String medidaLimpia = measure == null ? "" : measure.trim();
        if (ingredienteLimpio.isEmpty()) {
            return "-";
        }
        if (medidaLimpia.isEmpty()) {
            return ingredienteLimpio;
        }
        return ingredienteLimpio + " - " + medidaLimpia;
    }

    private String getResponse(String urlText) throws Exception {
        HttpURLConnection connection = null;
        BufferedReader reader = null;
        try {
            URL url = new URL(urlText);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            connection.connect();
            BufferedInputStream inputStream = new BufferedInputStream(connection.getInputStream());
            reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        } finally {
            if (reader != null) {
                reader.close();
            }
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
