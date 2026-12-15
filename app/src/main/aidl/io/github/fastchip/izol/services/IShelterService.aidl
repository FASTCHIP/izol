// IShelterService.aidl
package io.github.fastchip.izol.services;

import android.content.pm.ApplicationInfo;

import io.github.fastchip.izol.services.IAppInstallCallback;
import io.github.fastchip.izol.services.IGetAppsCallback;
import io.github.fastchip.izol.services.ILoadIconCallback;
import io.github.fastchip.izol.services.IStartActivityProxy;
import io.github.fastchip.izol.support.ApplicationInfoWrapper;
import io.github.fastchip.izol.support.UriForwardProxy;

interface IShelterService {
    void ping();
    void stopShelterService(boolean kill);
    void getApps(IGetAppsCallback callback, boolean showAll);
    void loadIcon(in ApplicationInfoWrapper info, ILoadIconCallback callback);
    void installApp(in ApplicationInfoWrapper app, IAppInstallCallback callback);
    void installApk(in UriForwardProxy uri, IAppInstallCallback callback);
    void uninstallApp(in ApplicationInfoWrapper app, IAppInstallCallback callback);
    void freezeApp(in ApplicationInfoWrapper app);
    void unfreezeApp(in ApplicationInfoWrapper app);
    boolean hasUsageStatsPermission();
    boolean hasSystemAlertPermission();
    boolean hasAllFileAccessPermission();
    List<String> getCrossProfileWidgetProviders();
    boolean setCrossProfileWidgetProviderEnabled(String pkgName, boolean enabled);
    void setStartActivityProxy(in IStartActivityProxy proxy);
    List<String> getCrossProfilePackages();
    void setCrossProfilePackages(in List<String> packages);
}
