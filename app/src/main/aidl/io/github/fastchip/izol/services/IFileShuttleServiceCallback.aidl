// IFileShuttleServiceCallback.aidl
package io.github.fastchip.izol.services;

import io.github.fastchip.izol.services.IFileShuttleService;

interface IFileShuttleServiceCallback {
    void callback(in IFileShuttleService service);
}
