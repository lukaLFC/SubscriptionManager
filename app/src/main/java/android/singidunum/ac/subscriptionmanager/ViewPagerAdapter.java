package android.singidunum.ac.subscriptionmanager;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class ViewPagerAdapter extends FragmentStateAdapter {
    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position){
            case 0: return new GroupsFragment();
            case 1: return new RequestsFragment();
            case 2: return new NotificationsFragment();
            case 3: return new AccountFragment();
            default: return new GroupsFragment();
        }
    }
    @Override
    public int getItemCount() {
        return 4;
    }
}
