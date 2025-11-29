package com.example.investcalc;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import com.example.investcalc.fragments.BreakEvenFragment;
import com.example.investcalc.fragments.OptimalSaleFragment;
import com.example.investcalc.fragments.NetProfitFragment;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        try {
            initializeViews();
            setupNavigation();

            // Загружаем первый фрагмент по умолчанию
            if (savedInstanceState == null) {
                loadBreakEvenFragment();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка инициализации: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    private void initializeViews() {
        drawerLayout = findViewById(R.id.drawer_layout);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Убираем дефолтный title для кастомного toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(true);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_menu);
            getSupportActionBar().setTitle("Калькулятор безубыточности");
        }

        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();

                if (itemId == R.id.nav_break_even) {
                    loadBreakEvenFragment();
                } else if (itemId == R.id.nav_optimal_sale) {
                    loadOptimalSaleFragment();
                } else if (itemId == R.id.nav_net_profit) {
                    loadNetProfitFragment();
                } else {
                    return false;
                }

                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            }
        });
    }

    private void setupNavigation() {
        // Базовая настройка
    }

    private void loadBreakEvenFragment() {
        try {
            Fragment fragment = new BreakEvenFragment();
            loadFragment(fragment);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Калькулятор безубыточности");
            }
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка загрузки: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void loadOptimalSaleFragment() {
        try {
            Fragment fragment = new OptimalSaleFragment();
            loadFragment(fragment);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Калькулятор продажи");
            }
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка загрузки: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void loadNetProfitFragment() {
        try {
            Fragment fragment = new NetProfitFragment();
            loadFragment(fragment);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Калькулятор прибыли");
            }
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка загрузки: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void loadFragment(Fragment fragment) {
        try {
            getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка фрагмента: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                drawerLayout.openDrawer(GravityCompat.START);
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
