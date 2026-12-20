package com.szabist.studentcard;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * Adapter that supplies fragments for the main ViewPager2 tab navigation.
 */
public class MainPagerAdapter extends FragmentStateAdapter {

    public static final int TAB_COUNT = 4;

    public MainPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 1:
                return new CoursesFragment();
            case 2:
                return new ServicesFragment();
            case 3:
                return new ModulesFragment();
            case 0:
            default:
                return new IdCardFragment();
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}
