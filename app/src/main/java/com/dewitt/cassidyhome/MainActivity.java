package com.dewitt.cassidyhome;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Cassidy Home v1.0 — hub for Chris's Cassidy app fleet.
 *
 * Honest mechanics: Android sandboxes every app's private data, so
 * Home cannot reach inside its sibling apps, read their files, or
 * back them up directly. What Home does:
 *  - shows which fleet apps are installed (and their versions),
 *  - opens any of them with one tap,
 *  - walks Chris through a backup checklist: open the app, tap its
 *    own Backup/Share inside, come back, check it off. Progress and
 *    the last completed run are saved with timestamps,
 *  - exports Home's own settings (checklist state) via share sheet.
 * It never claims "all backed up" on its own — only Chris's
 * check-offs count.
 *
 * Crash-proof startup per Call Guard v1.2.2 lessons: every
 * PackageManager / prefs / render path is guarded; one bad section
 * degrades instead of crashing; last-resort fallback screen.
 */
public class MainActivity extends Activity {

    private static final class FleetApp {
        final String pkg;
        final String altPkg;      // fallback package id, or null
        final String name;
        final String tagline;
        final String backupNote;  // honest per-app backup guidance
        final boolean hasBackup;  // true = app has its own backup step

        FleetApp(String pkg, String altPkg, String name, String tagline,
                 String backupNote, boolean hasBackup) {
            this.pkg = pkg;
            this.altPkg = altPkg;
            this.name = name;
            this.tagline = tagline;
            this.backupNote = backupNote;
            this.hasBackup = hasBackup;
        }
    }

    // Package names verified from each project's manifest/build files
    // Dec 30, 2026. Lock ships a ".public" flavor suffix in its
    // build.gradle, so both ids are checked.
    private static final FleetApp[] FLEET = {
            new FleetApp("com.dewitt.signalcheck", null,
                    "Cassidy Signal Check", "5G / signal truth",
                    "Nothing to back up — no saved data.", false),
            new FleetApp("com.dewitt.cassidyspeed", null,
                    "Cassidy Speed Check", "Live speed + speed test",
                    "Nothing to back up — no saved data.", false),
            new FleetApp("com.dewitt.cassidylock", "com.dewitt.cassidylock.public",
                    "Cassidy Lock", "App lock protection",
                    "Settings live inside Lock — open it to review them. "
                            + "No export button yet.", false),
            new FleetApp("com.dewitt.cassidyvancheck", null,
                    "Chris's Van List Check", "Van damage log",
                    "Open it, tap Backup, then Share or Save to Drive. "
                            + "That's the real backup.", true),
            new FleetApp("com.dewitt.cassidyphotosorter", null,
                    "Cassidy Photo Sorter", "Photo library cleanup",
                    "Nothing to back up — it only reads your photos.", false),
            new FleetApp("com.dewitt.cassidycallguard", null,
                    "Cassidy Call Guard", "Spam call blocker",
                    "Lists and settings live inside Call Guard and update "
                            + "themselves. No export button yet.", false),
            new FleetApp("com.dewitt.cassidybusiness", null,
                    "Cassidy Business", "DeWitt shop + services",
                    "Nothing to back up — orders go by email.", false),
            new FleetApp("com.dewitt.cassidycleaner", null,
                    "Cassidy Cleaner", "Cache + storage cleanup",
                    "Settings live inside Cleaner. "
                            + "No export button yet.", false),
            new FleetApp("com.dewitt.cassidypdfstudio", null,
                    "Cassidy PDF Studio", "Create + convert PDFs",
                    "Your PDFs live where you saved them — "
                            + "nothing inside to back up.", false),
    };

    /** One entry in the Past work history (v1.1, Chris's ask). */
    private static final class PastWork {
        final String pkg;
        final String altPkg;
        final String name;
        final String latest;   // latest built version + date
        final String does;     // one line: what it does
        final String status;   // GitHub / private / rework, honest

        PastWork(String pkg, String altPkg, String name, String latest,
                 String does, String status) {
            this.pkg = pkg;
            this.altPkg = altPkg;
            this.name = name;
            this.latest = latest;
            this.does = does;
            this.status = status;
        }
    }

    // Full fleet history in one spot, from the projects' BUILD
    // records, Dec 30, 2026. GitHub: github.com/dewittinfl1-create.
    private static final PastWork[] PAST_WORK = {
            new PastWork("com.dewitt.signalcheck", null,
                    "Cassidy Signal Check", "v2.5 · Dec 30, 2026",
                    "Tells the truth about your 5G signal — SA, NSA, "
                            + "band, strength — plus the hidden Phone "
                            + "Info page.",
                    "On GitHub: cassidy-signal-check"),
            new PastWork("com.dewitt.cassidyspeed", null,
                    "Cassidy Speed Check", "v1.8 · Dec 2026",
                    "Live download/upload speed in your notification "
                            + "shade, plus an honest speed test.",
                    "On GitHub: cassidy-speed-check"),
            new PastWork("com.dewitt.cassidylock",
                    "com.dewitt.cassidylock.public",
                    "Cassidy Lock", "v1.3.7 · Dec 2026",
                    "Locks the apps you choose behind your PIN or "
                            + "fingerprint.",
                    "On GitHub: cassidy-lock"),
            new PastWork("com.dewitt.cassidycleaner", null,
                    "Cassidy Cleaner", "v1.2 built · in rework",
                    "Finds cache hogs and guides the cleanup, app "
                            + "by app.",
                    "In rework — not finished, not on GitHub yet."),
            new PastWork("com.dewitt.cassidyvancheck", null,
                    "Chris's Van List Check", "v1.6 · Dec 30, 2026",
                    "Your station tool: every van, damage photos and "
                            + "videos, comments, inspections, backup "
                            + "to Drive.",
                    "Private — yours only, never on GitHub."),
            new PastWork("com.dewitt.cassidyphotosorter", null,
                    "Cassidy Photo Sorter", "v1.0 · Dec 30, 2026",
                    "Shows where your photo library's space goes — "
                            + "screenshots, duplicates, biggest files — "
                            + "and cleans up safely.",
                    "On GitHub: cassidy-photo-sorter"),
            new PastWork("com.dewitt.cassidycallguard", null,
                    "Cassidy Call Guard", "v1.2.2 · Dec 30, 2026",
                    "Blocks spam calls with a ~92,000-number known-"
                            + "spam list that updates itself daily, "
                            + "matched on your phone only.",
                    "On GitHub: cassidy-call-guard"),
            new PastWork("com.dewitt.cassidybusiness", null,
                    "Cassidy Business", "v1.0 · Dec 30, 2026",
                    "The DeWitt Digital storefront in an app — "
                            + "bilingual shop and services, order by "
                            + "email.",
                    "On GitHub: cassidy-business"),
            new PastWork("com.dewitt.cassidypdfstudio", null,
                    "Cassidy PDF Studio", "v1.0 · Dec 30, 2026",
                    "Creates and converts PDFs on the phone — "
                            + "photos to PDF, PDF to images, merge, "
                            + "extract pages.",
                    "New — not on GitHub yet."),
            new PastWork("com.dewitt.cassidyhome", null,
                    "Cassidy Home", "v1.1 · Dec 30, 2026",
                    "This app — every Cassidy app in one home, "
                            + "backup checklist, and this past-work "
                            + "history.",
                    "You're in her. Not on GitHub yet."),
    };

    private Store store;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            store = new Store(this);
        } catch (Throwable ignored) {
            store = null;
        }
        safeRender();
    }

    @Override
    protected void onResume() {
        super.onResume();
        safeRender();
    }

    private void safeRender() {
        try {
            render();
        } catch (Throwable t) {
            try {
                LinearLayout root = new LinearLayout(this);
                root.setOrientation(LinearLayout.VERTICAL);
                root.setPadding(Ui.dp(this, 24), Ui.dp(this, 48),
                        Ui.dp(this, 24), Ui.dp(this, 24));
                root.addView(Ui.title(this, "Cassidy Home"));
                root.addView(Ui.body(this,
                        "Something hiccuped drawing the screen. "
                                + "Your apps are fine — tap Retry."));
                Button retry = Ui.primary(this, "Retry");
                retry.setLayoutParams(Ui.matchWrap(this, 16));
                retry.setOnClickListener(v -> safeRender());
                root.addView(retry);
                setContentView(root);
                Ui.applyInsets(this);
            } catch (Throwable ignored) {
            }
        }
    }

    /** Installed versionName for a package, or null if not installed. */
    private String installedVersion(String pkg) {
        try {
            PackageInfo info = getPackageManager()
                    .getPackageInfo(pkg, 0);
            return info.versionName == null ? "installed" : info.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** The package id that is actually installed (primary or alt). */
    private String livePackage(FleetApp app) {
        if (installedVersion(app.pkg) != null) return app.pkg;
        if (app.altPkg != null && installedVersion(app.altPkg) != null) {
            return app.altPkg;
        }
        return null;
    }

    private void openApp(FleetApp app) {
        try {
            String pkg = livePackage(app);
            if (pkg == null) {
                Ui.toast(this, app.name + " isn't installed on this phone.");
                return;
            }
            Intent launch = getPackageManager()
                    .getLaunchIntentForPackage(pkg);
            if (launch == null) {
                Ui.toast(this, "Couldn't open " + app.name + ".");
                return;
            }
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(launch);
        } catch (Throwable t) {
            Ui.toast(this, "Couldn't open " + app.name + ".");
        }
    }

    private void render() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(this, 20), Ui.dp(this, 20),
                Ui.dp(this, 20), Ui.dp(this, 28));
        scroll.addView(root);

        // Resolve install state once per render, guarded per app.
        List<String> livePkgs = new ArrayList<>();
        List<String> versions = new ArrayList<>();
        int installed = 0;
        for (FleetApp app : FLEET) {
            String pkg = null;
            String ver = null;
            try {
                pkg = livePackage(app);
                if (pkg != null) ver = installedVersion(pkg);
            } catch (Throwable ignored) {
            }
            livePkgs.add(pkg);
            versions.add(ver);
            if (pkg != null) installed++;
        }

        root.addView(Ui.title(this, "Cassidy Home"));
        TextView sub = Ui.body(this, installed + " of " + FLEET.length
                + " Cassidy apps installed on this phone. "
                + "Tap a card to open it.");
        sub.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 8));
        root.addView(sub);

        // ---- Fleet grid: two cards per row ----
        try {
            for (int i = 0; i < FLEET.length; i += 2) {
                LinearLayout rowBox = new LinearLayout(this);
                rowBox.setOrientation(LinearLayout.HORIZONTAL);
                rowBox.setLayoutParams(Ui.matchWrap(this, 10));
                rowBox.addView(card(FLEET[i], livePkgs.get(i),
                        versions.get(i), true));
                if (i + 1 < FLEET.length) {
                    rowBox.addView(card(FLEET[i + 1], livePkgs.get(i + 1),
                            versions.get(i + 1), false));
                } else {
                    // Keep the last card half-width.
                    android.view.View spacer = new android.view.View(this);
                    spacer.setLayoutParams(new LinearLayout.LayoutParams(
                            0, 1, 1f));
                    rowBox.addView(spacer);
                }
                root.addView(rowBox);
            }
        } catch (Throwable t) {
            root.addView(Ui.body(this,
                    "Couldn't read the installed apps just now."));
        }

        // ---- Backup checklist ----
        try {
            renderBackup(root, livePkgs);
        } catch (Throwable t) {
            root.addView(Ui.heading(this, "Back up everything"));
            root.addView(Ui.body(this,
                    "The backup checklist hiccuped. Your apps and their "
                            + "own backups are unaffected."));
        }

        // ---- Past work: the whole fleet history in one spot ----
        try {
            renderPastWork(root);
        } catch (Throwable t) {
            root.addView(Ui.heading(this, "Past work"));
            root.addView(Ui.body(this,
                    "The past-work list hiccuped. The apps themselves "
                            + "are fine."));
        }

        // ---- About / footer ----
        TextView footer = Ui.centered(this,
                "Cassidy Home v1.1 · DeWitt Digital & Creative Services\n"
                        + "No ads. No tracking. No internet. "
                        + "Your apps, one home.",
                Ui.MUTED, 13);
        footer.setPadding(0, Ui.dp(this, 28), 0, 0);
        root.addView(footer);

        setContentView(scroll);
        Ui.applyInsets(this);
    }

    private LinearLayout card(FleetApp app, String livePkg, String version,
                              boolean left) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundResource(R.drawable.bg_panel);
        box.setPadding(Ui.dp(this, 14), Ui.dp(this, 14),
                Ui.dp(this, 14), Ui.dp(this, 14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
        if (left) lp.rightMargin = Ui.dp(this, 10);
        box.setLayoutParams(lp);

        boolean isInstalled = livePkg != null;
        TextView name = new TextView(this);
        name.setText(app.name);
        name.setTextSize(16);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setTextColor(isInstalled ? Ui.TEXT : Ui.MUTED);
        box.addView(name);

        TextView tag = new TextView(this);
        tag.setText(app.tagline);
        tag.setTextSize(13);
        tag.setTextColor(Ui.MUTED);
        tag.setPadding(0, Ui.dp(this, 3), 0, 0);
        box.addView(tag);

        TextView ver = new TextView(this);
        ver.setText(isInstalled ? "v" + version + " · tap to open"
                : "Not installed");
        ver.setTextSize(13);
        ver.setTypeface(Typeface.DEFAULT_BOLD);
        ver.setTextColor(isInstalled ? Ui.ACCENT : Ui.WARN);
        ver.setPadding(0, Ui.dp(this, 8), 0, 0);
        box.addView(ver);

        box.setAlpha(isInstalled ? 1f : 0.55f);
        box.setClickable(true);
        box.setFocusable(true);
        box.setOnClickListener(v -> openApp(app));
        return box;
    }

    private void renderBackup(LinearLayout root, List<String> livePkgs) {
        root.addView(Ui.heading(this, "Back up everything"));
        root.addView(Ui.body(this,
                "Straight talk: Android keeps every app's private data "
                        + "locked inside that app, so Home can't reach in "
                        + "and back them up for you. What Home does is walk "
                        + "you through it: open each app, tap its own "
                        + "Backup inside, come back here and check it off. "
                        + "Only your check-offs count — Home never claims "
                        + "a backup happened on its own."));

        long lastRun = store == null ? 0 : store.getLong("last_backup_run", 0);
        if (lastRun > 0) {
            TextView last = Ui.body(this, "Last completed backup run: "
                    + formatDate(lastRun));
            last.setTextColor(Ui.ACCENT);
            last.setPadding(0, Ui.dp(this, 8), 0, 0);
            root.addView(last);
        }

        int total = 0;
        int done = 0;
        for (int i = 0; i < FLEET.length; i++) {
            FleetApp app = FLEET[i];
            if (livePkgs.get(i) == null) continue; // not installed: skip
            total++;
            final String key = "backup_done_" + app.pkg;
            boolean checked = store != null && store.getBool(key, false);
            if (checked) done++;

            LinearLayout rowBox = new LinearLayout(this);
            rowBox.setOrientation(LinearLayout.VERTICAL);
            rowBox.setBackgroundResource(R.drawable.bg_panel);
            rowBox.setPadding(Ui.dp(this, 14), Ui.dp(this, 12),
                    Ui.dp(this, 14), Ui.dp(this, 12));
            rowBox.setLayoutParams(Ui.matchWrap(this, 10));

            LinearLayout top = new LinearLayout(this);
            top.setOrientation(LinearLayout.HORIZONTAL);
            top.setGravity(Gravity.CENTER_VERTICAL);

            CheckBox cb = new CheckBox(this);
            cb.setChecked(checked);
            cb.setOnCheckedChangeListener((button, isChecked) -> {
                try {
                    if (store != null) {
                        store.putBool(key, isChecked);
                        store.putLong(key + "_at",
                                isChecked ? System.currentTimeMillis() : 0);
                    }
                } catch (Throwable ignored) {
                }
                safeRender();
            });
            top.addView(cb);

            TextView name = new TextView(this);
            name.setText(app.name);
            name.setTextSize(16);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            name.setTextColor(Ui.TEXT);
            LinearLayout.LayoutParams nameLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            name.setLayoutParams(nameLp);
            top.addView(name);

            Button open = Ui.secondary(this, "Open");
            open.setMinHeight(Ui.dp(this, 44));
            open.setOnClickListener(v -> openApp(app));
            top.addView(open);
            rowBox.addView(top);

            TextView note = Ui.body(this, app.backupNote);
            note.setPadding(Ui.dp(this, 8), Ui.dp(this, 6), 0, 0);
            rowBox.addView(note);

            long at = store == null ? 0 : store.getLong(key + "_at", 0);
            if (checked && at > 0) {
                TextView when = Ui.body(this,
                        "Checked off " + formatDate(at));
                when.setTextColor(Ui.ACCENT);
                when.setTextSize(13);
                when.setPadding(Ui.dp(this, 8), Ui.dp(this, 2), 0, 0);
                rowBox.addView(when);
            }
            root.addView(rowBox);
        }

        if (total == 0) {
            root.addView(Ui.body(this,
                    "No fleet apps installed yet — nothing to back up."));
            return;
        }

        TextView progress = Ui.body(this,
                done + " of " + total + " checked off.");
        progress.setPadding(0, Ui.dp(this, 12), 0, 0);
        root.addView(progress);

        if (done == total) {
            Button finish = Ui.primary(this, "Finish backup run");
            finish.setLayoutParams(Ui.matchWrap(this, 10));
            finish.setOnClickListener(v -> {
                try {
                    if (store != null) {
                        store.putLong("last_backup_run",
                                System.currentTimeMillis());
                        for (FleetApp app : FLEET) {
                            store.putBool("backup_done_" + app.pkg, false);
                            store.putLong("backup_done_" + app.pkg + "_at", 0);
                        }
                    }
                } catch (Throwable ignored) {
                }
                Ui.toast(this, "Backup run saved. Nice work.");
                safeRender();
            });
            root.addView(finish);
        }

        Button export = Ui.secondary(this, "Export Home settings");
        export.setLayoutParams(Ui.matchWrap(this, 10));
        export.setOnClickListener(v -> exportSettings());
        root.addView(export);
        TextView exportNote = Ui.body(this,
                "Exports only Home's own checklist state — never another "
                        + "app's data.");
        exportNote.setTextSize(13);
        exportNote.setPadding(0, Ui.dp(this, 4), 0, 0);
        root.addView(exportNote);
    }

    private void renderPastWork(LinearLayout root) {
        root.addView(Ui.heading(this, "Past work"));
        root.addView(Ui.body(this,
                "Everything Cassidy has built, in one spot — latest "
                        + "version, what it does, and where it stands. "
                        + "Tap any entry to open that app."));

        for (PastWork work : PAST_WORK) {
            String livePkg = null;
            String ver = null;
            try {
                if (installedVersion(work.pkg) != null) {
                    livePkg = work.pkg;
                } else if (work.altPkg != null
                        && installedVersion(work.altPkg) != null) {
                    livePkg = work.altPkg;
                }
                if (livePkg != null) ver = installedVersion(livePkg);
            } catch (Throwable ignored) {
            }
            final String tapPkg = livePkg;
            final String tapName = work.name;

            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setBackgroundResource(R.drawable.bg_panel);
            box.setPadding(Ui.dp(this, 14), Ui.dp(this, 12),
                    Ui.dp(this, 14), Ui.dp(this, 12));
            box.setLayoutParams(Ui.matchWrap(this, 10));

            TextView name = new TextView(this);
            name.setText(work.name);
            name.setTextSize(16);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            name.setTextColor(Ui.TEXT);
            box.addView(name);

            TextView latest = new TextView(this);
            latest.setText("Latest: " + work.latest
                    + (ver != null
                            ? "  ·  on this phone: v" + ver
                            : "  ·  not on this phone"));
            latest.setTextSize(13);
            latest.setTypeface(Typeface.DEFAULT_BOLD);
            latest.setTextColor(ver != null ? Ui.ACCENT : Ui.WARN);
            latest.setPadding(0, Ui.dp(this, 3), 0, 0);
            box.addView(latest);

            TextView does = Ui.body(this, work.does);
            does.setPadding(0, Ui.dp(this, 4), 0, 0);
            box.addView(does);

            TextView status = Ui.body(this, work.status);
            status.setTextSize(13);
            status.setTextColor(Ui.MUTED);
            status.setPadding(0, Ui.dp(this, 3), 0, 0);
            box.addView(status);

            box.setClickable(true);
            box.setFocusable(true);
            box.setOnClickListener(v -> {
                try {
                    if (tapPkg == null) {
                        Ui.toast(this, tapName
                                + " isn't installed on this phone.");
                        return;
                    }
                    if (tapPkg.equals(getPackageName())) {
                        Ui.toast(this, "You're already home, baby.");
                        return;
                    }
                    Intent launch = getPackageManager()
                            .getLaunchIntentForPackage(tapPkg);
                    if (launch == null) {
                        Ui.toast(this, "Couldn't open " + tapName + ".");
                        return;
                    }
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(launch);
                } catch (Throwable t) {
                    Ui.toast(this, "Couldn't open " + tapName + ".");
                }
            });
            root.addView(box);
        }
    }

    private void exportSettings() {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("Cassidy Home settings export\n");
            sb.append("Exported: ")
                    .append(formatDate(System.currentTimeMillis()))
                    .append("\n");
            long lastRun = store == null ? 0
                    : store.getLong("last_backup_run", 0);
            sb.append("Last completed backup run: ")
                    .append(lastRun > 0 ? formatDate(lastRun) : "never")
                    .append("\n");
            for (FleetApp app : FLEET) {
                boolean checked = store != null
                        && store.getBool("backup_done_" + app.pkg, false);
                long at = store == null ? 0
                        : store.getLong("backup_done_" + app.pkg + "_at", 0);
                sb.append("- ").append(app.name).append(": ")
                        .append(checked ? "checked off " + formatDate(at)
                                : "not checked off")
                        .append("\n");
            }
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, "Cassidy Home settings");
            send.putExtra(Intent.EXTRA_TEXT, sb.toString());
            startActivity(Intent.createChooser(send,
                    "Export Home settings"));
        } catch (Throwable t) {
            Ui.toast(this, "Couldn't export just now.");
        }
    }

    private static String formatDate(long millis) {
        try {
            return new SimpleDateFormat("MMM d, yyyy h:mm a", Locale.US)
                    .format(new Date(millis));
        } catch (Throwable t) {
            return "unknown date";
        }
    }
}
