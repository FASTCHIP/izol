// IGetAppsCallback.aidl
package io.github.fastchip.izol.services;

import io.github.fastchip.izol.support.ApplicationInfoWrapper;

interface IGetAppsCallback {
    void callback(in List<ApplicationInfoWrapper> apps);
}
