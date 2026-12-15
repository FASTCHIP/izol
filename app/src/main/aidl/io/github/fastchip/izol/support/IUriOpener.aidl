// IUriOpener.aidl
package io.github.fastchip.izol.support;

import android.os.ParcelFileDescriptor;

interface IUriOpener {
    ParcelFileDescriptor openFile(in String mode);
}
