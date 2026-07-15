
package com.apna.pgapp.activities;

import android.net.ConnectivityManager;
import android.net.Network;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.apna.pgapp.R;
import com.apna.pgapp.utils.NetworkUtil;

public abstract class BaseActivity extends AppCompatActivity {
    protected LinearLayout noInternetLayout;
    protected LinearLayout mainContentLayout;
    protected Button retryButton;
    private ConnectivityManager.NetworkCallback networkCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    protected void setupInternetHandling(LinearLayout mainContent, LinearLayout noInternet, Button retry) {
        this.mainContentLayout = mainContent;
        this.noInternetLayout = noInternet;
        this.retryButton = retry;

        checkInternetAndUpdateUI();

        if (retryButton != null) {
            retryButton.setOnClickListener(v -> checkInternetAndUpdateUI());
        }

        registerNetworkCallback();
    }

    private void checkInternetAndUpdateUI() {
        if (NetworkUtil.isInternetAvailable(this)) {
            showMainContent();
            loadData();
        } else {
            showNoInternet();
        }
    }

    private void showMainContent() {
        if (mainContentLayout != null && noInternetLayout != null) {
            mainContentLayout.setVisibility(View.VISIBLE);
            noInternetLayout.setVisibility(View.GONE);
        }
    }

    private void showNoInternet() {
        if (mainContentLayout != null && noInternetLayout != null) {
            mainContentLayout.setVisibility(View.GONE);
            noInternetLayout.setVisibility(View.VISIBLE);
        }
    }

    private void registerNetworkCallback() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            networkCallback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(@NonNull Network network) {
                    runOnUiThread(() -> {
                        showMainContent();
                        loadData();
                    });
                }

                @Override
                public void onLost(@NonNull Network network) {
                    runOnUiThread(() -> showNoInternet());
                }
            };
            NetworkUtil.registerNetworkCallback(this, networkCallback);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (networkCallback != null) {
            NetworkUtil.unregisterNetworkCallback(this, networkCallback);
        }
    }

    private android.app.ProgressDialog progressDialog;

    protected void showProgressDialog(String message) {
        if (progressDialog == null) {
            progressDialog = new android.app.ProgressDialog(this);
            progressDialog.setIndeterminate(true);
            progressDialog.setCancelable(false);
        }
        progressDialog.setMessage(message);
        progressDialog.show();
    }

    protected void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    protected abstract void loadData();
}
