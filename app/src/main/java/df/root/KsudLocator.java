package df.root;

import android.content.pm.ApplicationInfo;

import java.io.File;

/**
 * Finds the ksud daemon an SU manager exposes from its nativeLibraryDir.
 *
 * <p>KernelSU and its older derivatives ship the daemon as {@code libksud.so},
 * and DirtyFrag has always staged that file. SukiSU Nova instead randomizes the
 * packaged name on every release build: the daemon is {@code lib<random>.so},
 * and no stable filename is left to look for. It is still the multi-megabyte
 * file in that directory while the JNI bridges beside it are tens of KB, so the
 * largest {@code .so} is the daemon.
 *
 * <p>The fallback stays scoped to the SukiSU Nova package names on purpose:
 * treating "the largest .so" as a manager for every installed app would turn the
 * picker into a list of every app with native code (browsers, games, messaging
 * apps) and regress the managers this app already supports.
 */
final class KsudLocator {

    private static final String KSUD_LIB = "libksud.so";

    /** A ksud daemon is multi-MB; the JNI bridges in the same directory are tens
     *  of KB. One MiB separates the two with a wide margin. */
    private static final long MIN_DAEMON_BYTES = 1L << 20;

    private KsudLocator() {
    }

    /** Null when the app does not expose a ksud binary this app can stage. */
    static File resolve(ApplicationInfo app) {
        if (app == null || app.nativeLibraryDir == null) return null;
        File dir = new File(app.nativeLibraryDir);
        File libksud = new File(dir, KSUD_LIB);
        if (libksud.isFile()) return libksud;
        if (!usesRandomizedKsudName(app.packageName)) return null;
        return largestDaemon(dir);
    }

    /** Official SukiSU Nova, its PR builds, and the SukiSU Ultra packages the
     *  project was renamed from all rewrite the packaged daemon name. */
    private static boolean usesRandomizedKsudName(String packageName) {
        if (packageName == null) return false;
        switch (packageName) {
            case "com.sukisu.nova":
            case "com.sukisu.nova.pr":
            case "com.sukisu.ultra":
            case "com.sukisu.ultra.pr":
                return true;
            default:
                return false;
        }
    }

    private static File largestDaemon(File dir) {
        File[] libs = dir.listFiles((d, name) -> name.endsWith(".so"));
        if (libs == null) return null;
        File largest = null;
        for (File lib : libs) {
            if (!lib.isFile()) continue;
            if (largest == null || lib.length() > largest.length()) largest = lib;
        }
        return largest != null && largest.length() >= MIN_DAEMON_BYTES ? largest : null;
    }
}
