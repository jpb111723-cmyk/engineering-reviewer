package com.engineeringreviewer.app;

import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.util.DisplayMetrics;

import androidx.browser.customtabs.CustomTabsCallback;
import androidx.browser.customtabs.CustomTabsClient;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.browser.customtabs.CustomTabsServiceConnection;
import androidx.browser.customtabs.CustomTabsSession;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/**
 * Opens a web page in Chrome's "partial custom tab": a bottom sheet over the app
 * (the app stays visible above it). Falls back to a normal full-screen tab,
 * and finally to the default browser, if partial tabs are not supported.
 */
@CapacitorPlugin(name = "SearchSheet")
public class SearchSheetPlugin extends Plugin {
    private CustomTabsSession session;
    private CustomTabsServiceConnection connection;
    private String browserPackage;

    @Override
    public void load() {
        try {
            browserPackage = CustomTabsClient.getPackageName(getContext(), null);
            if (browserPackage == null) {
                return;
            }
            connection = new CustomTabsServiceConnection() {
                @Override
                public void onCustomTabsServiceConnected(ComponentName name, CustomTabsClient client) {
                    try {
                        client.warmup(0L);
                        session = client.newSession(new CustomTabsCallback());
                    } catch (Exception ignored) {
                    }
                }

                @Override
                public void onServiceDisconnected(ComponentName name) {
                    session = null;
                }
            };
            CustomTabsClient.bindCustomTabsService(getContext(), browserPackage, connection);
        } catch (Exception ignored) {
        }
    }

    @PluginMethod
    public void open(final PluginCall call) {
        final String url = call.getString("url");
        if (url == null || !(url.startsWith("https://") || url.startsWith("http://"))) {
            call.reject("Invalid URL");
            return;
        }
        Double f = call.getDouble("heightFraction", 0.55);
        final double frac = (f == null) ? 0.55 : Math.max(0.5, Math.min(0.95, f.doubleValue()));
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    DisplayMetrics dm = getActivity().getResources().getDisplayMetrics();
                    int heightPx = (int) (dm.heightPixels * frac);
                    CustomTabsIntent.Builder builder = (session != null)
                            ? new CustomTabsIntent.Builder(session)
                            : new CustomTabsIntent.Builder();
                    builder.setInitialActivityHeightPx(heightPx, CustomTabsIntent.ACTIVITY_HEIGHT_ADJUSTABLE);
                    builder.setShowTitle(true);
                    CustomTabsIntent tab = builder.build();
                    tab.intent.setData(Uri.parse(url));
                    if (browserPackage != null) {
                        tab.intent.setPackage(browserPackage);
                    }
                    getActivity().startActivityForResult(tab.intent, 9731);
                    JSObject ret = new JSObject();
                    ret.put("opened", true);
                    call.resolve(ret);
                } catch (Exception e) {
                    try {
                        getActivity().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                        JSObject ret = new JSObject();
                        ret.put("opened", true);
                        ret.put("fallback", true);
                        call.resolve(ret);
                    } catch (Exception e2) {
                        call.reject("Could not open the search window: " + e2.getMessage());
                    }
                }
            }
        });
    }

    @Override
    protected void handleOnDestroy() {
        try {
            if (connection != null) {
                getContext().unbindService(connection);
            }
        } catch (Exception ignored) {
        }
    }
}
