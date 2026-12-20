package com.szabist.studentcard;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ViewPager2 viewPager;
    private TabLayout tabLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        PreferencesManager prefs = new PreferencesManager(this);
        PreferencesManager.applyTheme(prefs.getThemeMode());
        prefs.ensureDefaultSession();
        NotificationHelper.ensureChannels(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        viewPager = findViewById(R.id.view_pager);
        tabLayout = findViewById(R.id.tab_layout);

        setupDrawer(toolbar);
        setupTabsAndPager();
        setupBackNavigation();
    }

    private void setupDrawer(Toolbar toolbar) {
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.nav_open_drawer,
                R.string.nav_close_drawer
        );
        toggle.getDrawerArrowDrawable().setColor(getColor(R.color.text_white));
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);
        navigationView.setCheckedItem(R.id.nav_id_card);
    }

    private void setupTabsAndPager() {
        MainPagerAdapter pagerAdapter = new MainPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 1:
                    tab.setText(R.string.tab_courses);
                    break;
                case 2:
                    tab.setText(R.string.tab_services);
                    break;
                case 3:
                    tab.setText("Modules");
                    break;
                case 0:
                default:
                    tab.setText(R.string.tab_id_card);
                    break;
            }
        }).attach();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                if (position == 0) {
                    navigationView.setCheckedItem(R.id.nav_id_card);
                } else if (position == 1) {
                    navigationView.setCheckedItem(R.id.nav_courses);
                } else if (position == 2) {
                    navigationView.setCheckedItem(R.id.nav_services);
                } else if (position == 3) {
                    navigationView.setCheckedItem(R.id.nav_modules);
                }
            }
        });
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (viewPager.getCurrentItem() != 0) {
                    viewPager.setCurrentItem(0, true);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_share) {
            shareStudentCard();
            return true;
        } else if (id == R.id.action_verify) {
            showVerificationDialog();
            return true;
        } else if (id == R.id.action_call) {
            dialStudent();
            return true;
        } else if (id == R.id.action_refresh) {
            Toast.makeText(this, "Student Card & Academic Data Refreshed", Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_id_card) {
            viewPager.setCurrentItem(0, true);
        } else if (id == R.id.nav_courses) {
            viewPager.setCurrentItem(1, true);
        } else if (id == R.id.nav_services) {
            viewPager.setCurrentItem(2, true);
        } else if (id == R.id.nav_modules) {
            viewPager.setCurrentItem(3, true);
        } else if (id == R.id.nav_offline_sync) {
            startActivity(new Intent(this, OfflineSyncActivity.class));
        } else if (id == R.id.nav_rest_api) {
            startActivity(new Intent(this, RestApiActivity.class));
        } else if (id == R.id.nav_webview) {
            startActivity(new Intent(this, WebViewActivity.class));
        } else if (id == R.id.nav_maps) {
            startActivity(new Intent(this, MapActivity.class));
        } else if (id == R.id.nav_notifications) {
            startActivity(new Intent(this, NotificationsActivity.class));
        } else if (id == R.id.nav_ocr) {
            startActivity(new Intent(this, OcrActivity.class));
        } else if (id == R.id.nav_call) {
            dialStudent();
        } else if (id == R.id.nav_share) {
            shareStudentCard();
        } else if (id == R.id.nav_verify) {
            showVerificationDialog();
        } else if (id == R.id.nav_about) {
            showAboutDialog();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void dialStudent() {
        Intent callIntent = new Intent(Intent.ACTION_DIAL);
        callIntent.setData(Uri.parse("tel:" + IdCardFragment.PHONE_NO));
        startActivity(callIntent);
    }

    private void shareStudentCard() {
        String shareText = "\uD83C\uDF93 *SZABIST Digital Student Card*\n"
                + "Name: " + IdCardFragment.STUDENT_NAME + "\n"
                + "Father Name: " + IdCardFragment.FATHER_NAME + "\n"
                + "Department: " + IdCardFragment.DEPARTMENT + "\n"
                + "Reg No: " + IdCardFragment.REG_NO + "\n"
                + "Phone: " + IdCardFragment.PHONE_NO;

        Intent sendIntent = new Intent(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        sendIntent.setType("text/plain");
        startActivity(Intent.createChooser(sendIntent, "Share Student ID Card"));
    }

    private void showVerificationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Card Verification")
                .setMessage("Student: " + IdCardFragment.STUDENT_NAME
                        + "\nReg No: " + IdCardFragment.REG_NO
                        + "\nCampus: " + IdCardFragment.UNI_NAME
                        + "\nStatus: ACTIVE & VERIFIED"
                        + "\nValid Thru: 09/2028")
                .setPositiveButton("OK", null)
                .show();
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("SZABIST Student Card")
                .setMessage("Digital Student Identity Card for SZABIST Islamabad.\n\nIncludes Digital ID, Enrolled Courses, and Campus Services.")
                .setPositiveButton("Close", null)
                .show();
    }
}
