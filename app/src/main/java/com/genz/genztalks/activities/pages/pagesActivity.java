package com.genz.genztalks.activities.pages;

import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Html;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;
import com.genz.genztalks.activities.authentication.LoginActivity;
import com.genz.genztalks.activities.block.BlockedActivity;
import com.genz.genztalks.activities.edit.editActivity;
import com.genz.genztalks.activities.followers.followerActivity;
import com.genz.genztalks.activities.following.followingActivity;
import com.genz.genztalks.activities.post.SavePostActivity;
import com.genz.genztalks.activities.setting.SettingActivity;
import com.genz.genztalks.activities.transaction.walletActivity;
import com.genz.genztalks.adapter.AboutAdapter;
import com.genz.genztalks.adapter.ContactAdapter;
import com.genz.genztalks.adapter.FaqAdapter;
import com.genz.genztalks.adapter.PagesAdapter;
import com.genz.genztalks.helper.BaseActivity;
import com.genz.genztalks.model.data.pageData;
import com.genz.genztalks.model.response.pagesResponse;
import com.genz.genztalks.network.MainViewModel;
import com.genz.genztalks.utils.SharedPref;
import com.genz.genztalks.utils.socket.SocketManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class pagesActivity extends BaseActivity {

    private MainViewModel viewModel;

    private RecyclerView recyclerView;
    private TextView txt;
    private ProgressBar progressBar;

    private PagesAdapter adapter;

    private ImageView dots;

    private String slug;

    private ImageView back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_pages);
        int bgColor = ContextCompat.getColor(this, R.color.auth_bg_start);
        setStatusBar(bgColor);
        getWindow().setNavigationBarColor(bgColor);

        txt = findViewById(R.id.txt);
        recyclerView = findViewById(R.id.Recycler);
        progressBar = findViewById(R.id.Progressbar);
        back = findViewById(R.id.back);
        dots = findViewById(R.id.dots);

        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        dots.setOnClickListener(view -> {
            showBottomSheet();
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        slug = getIntent().getStringExtra("SLUG");

        loadPage();
    }



    public void showBottomSheet() {

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_layout6, null);
        dialog.setContentView(view);

        TextView delete = view.findViewById(R.id.delete);

        View clickDelete = view.findViewById(R.id.clickDelete);



        View.OnClickListener deleteClick = v -> {
            dialog.dismiss();

            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                deleteAccountDialog();
            }, 200);
        };

        delete.setOnClickListener(deleteClick);
        clickDelete.setOnClickListener(deleteClick);


        dialog.show();
    }


    private void deleteAccountDialog() {

        if (isFinishing() || isDestroyed()) return;

        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.delete_account_dialog);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            dialog.getWindow().setGravity(Gravity.CENTER);

            dialog.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            dialog.getWindow().setDimAmount(0f);
        }

        dialog.setCancelable(true);

        dialog.findViewById(R.id.cancelbtn).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.cross).setOnClickListener(v -> dialog.dismiss());

        View deleteBtn = dialog.findViewById(R.id.deletebtn);

        deleteBtn.setOnClickListener(v -> {

            deleteBtn.setEnabled(false);

            viewModel.delete().observe(this, response -> {

                if (response == null) return;

                switch (response.status) {

                    case LOADING:
                        break;

                    case SUCCESS:
                        deleteBtn.setEnabled(true);

                        if (response.data != null) {

                            if (response.data.getDeleted()) {
                                dialog.dismiss();
                                logout();
                            } else {
                                Toast.makeText(this,
                                        response.data.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            }
                        }
                        break;

                    case ERROR:
                        deleteBtn.setEnabled(true);

                        Toast.makeText(this,
                                response.message,
                                Toast.LENGTH_SHORT).show();
                        break;
                }
            });
        });

        dialog.show();
    }


    private void logout() {

        SocketManager.getInstance().disconnect();
        SharedPref.getInstance(this).clear();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        finish();
    }

    /**
     * Parses an FAQ page's content into a list of question/answer pairs.
     * Supports several common formats returned by the backend:
     *  - HTML with <p>, <br>, <strong> etc.
     *  - Numbered lists: "1. How do I ...?\nAnswer..."
     *  - Q/A style: "Q: ...?\nA: ..."
     *  - Plain paragraphs where questions end with "?"
     */
    private List<FaqAdapter.FaqItem> parseFaq(String raw) {
        List<FaqAdapter.FaqItem> result = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return result;

        String plain;
        if (raw.contains("<") && raw.contains(">")) {
            plain = Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString();
        } else {
            plain = raw;
        }

        plain = plain.replace("\u00A0", " ").replaceAll("[ \\t]+", " ").trim();

        String[] lines = plain.split("\\r?\\n");

        Pattern leader = Pattern.compile(
                "^\\s*(?:\\d+[.)\\]]|[Qq][:.\\s]|FAQ\\s*\\d*[:.]?|•|-|\\*)\\s*(.*)$");
        Pattern answerLeader = Pattern.compile("^\\s*[Aa][:.\\s]\\s*(.*)$");

        String currentQ = null;
        StringBuilder currentA = new StringBuilder();

        for (String rawLine : lines) {
            String line = rawLine == null ? "" : rawLine.trim();
            if (line.isEmpty()) {
                if (currentA.length() > 0) currentA.append("\n");
                continue;
            }

            Matcher leaderMatch = leader.matcher(line);
            String stripped = leaderMatch.matches() ? leaderMatch.group(1).trim() : line;

            boolean looksLikeQuestion = stripped.endsWith("?")
                    || (leaderMatch.matches() && stripped.endsWith("?"));

            if (looksLikeQuestion) {
                if (currentQ != null) {
                    result.add(new FaqAdapter.FaqItem(currentQ, currentA.toString().trim()));
                    currentA.setLength(0);
                }
                currentQ = stripped;
            } else {
                Matcher am = answerLeader.matcher(line);
                String toAppend = am.matches() ? am.group(1) : (leaderMatch.matches() ? stripped : line);
                if (currentA.length() > 0) currentA.append("\n");
                currentA.append(toAppend);
            }
        }

        if (currentQ != null) {
            result.add(new FaqAdapter.FaqItem(currentQ, currentA.toString().trim()));
        }

        return result;
    }

    /**
     * Converts the raw Contact Us content into a rich list of entries:
     *  - Always starts with a decorative header card
     *  - Extracts email addresses, phone numbers and URLs as actionable rows
     *  - Appends any remaining plain text as a "More information" note card
     */
    private List<ContactAdapter.Entry> buildContactEntries(String raw) {
        List<ContactAdapter.Entry> entries = new ArrayList<>();

        ContactAdapter.Entry header = new ContactAdapter.Entry(ContactAdapter.TYPE_HEADER);
        entries.add(header);

        String plain;
        if (raw != null && raw.contains("<") && raw.contains(">")) {
            plain = Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString();
        } else {
            plain = raw == null ? "" : raw;
        }

        plain = plain.replace("\u00A0", " ").trim();

        Pattern emailPat = Pattern.compile(
                "[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}");
        Pattern urlPat = Pattern.compile(
                "(https?://)?(www\\.)?[A-Za-z0-9][A-Za-z0-9\\-]*(?:\\.[A-Za-z0-9\\-]+)+(?:/[\\w./?&#=+\\-%]*)?");
        Pattern phonePat = Pattern.compile(
                "(?:\\+\\d{1,3}[\\s\\-]?)?(?:\\(?\\d{2,4}\\)?[\\s\\-]?)?\\d{3,4}[\\s\\-]?\\d{3,4}");

        String remaining = plain;

        // Emails
        Matcher em = emailPat.matcher(plain);
        List<String> seen = new ArrayList<>();
        while (em.find()) {
            String v = em.group();
            if (!seen.contains(v.toLowerCase())) {
                seen.add(v.toLowerCase());
                ContactAdapter.Entry e = new ContactAdapter.Entry(ContactAdapter.TYPE_ACTION);
                e.title = "Email us";
                e.value = v;
                e.iconRes = R.drawable.ic_email;
                e.actionKind = ContactAdapter.ACTION_EMAIL;
                entries.add(e);
            }
            remaining = remaining.replace(v, " ");
        }

        // URLs (skip anything that matches email host part)
        Matcher um = urlPat.matcher(plain);
        while (um.find()) {
            String v = um.group();
            // avoid re-capturing domains already consumed as emails
            if (plain.contains("@" + v) || plain.contains(v + "@")) continue;
            String key = v.toLowerCase();
            if (key.endsWith(".")) key = key.substring(0, key.length() - 1);
            if (!key.contains(".") || seen.contains(key)) continue;
            // filter out very short matches that are unlikely to be real domains
            if (key.length() < 5) continue;
            seen.add(key);
            ContactAdapter.Entry e = new ContactAdapter.Entry(ContactAdapter.TYPE_ACTION);
            e.title = "Visit website";
            e.value = v;
            e.iconRes = R.drawable.ic_globe;
            e.actionKind = ContactAdapter.ACTION_URL;
            entries.add(e);
            remaining = remaining.replace(v, " ");
        }

        // Phones
        Matcher pm = phonePat.matcher(remaining);
        while (pm.find()) {
            String v = pm.group().trim();
            String digits = v.replaceAll("[^0-9]", "");
            if (digits.length() < 7 || digits.length() > 15) continue;
            if (seen.contains(v.toLowerCase())) continue;
            seen.add(v.toLowerCase());
            ContactAdapter.Entry e = new ContactAdapter.Entry(ContactAdapter.TYPE_ACTION);
            e.title = "Call us";
            e.value = v;
            e.iconRes = R.drawable.telephone;
            e.actionKind = ContactAdapter.ACTION_PHONE;
            entries.add(e);
            remaining = remaining.replace(v, " ");
        }

        // Any leftover descriptive text becomes a note card
        String note = remaining
                .replaceAll("(?i)\\byou can (?:reach|contact|email|call)\\b", "")
                .replaceAll("(?i)\\bus at\\b", "")
                .replaceAll("(?i)\\bfor any queries?\\b", "")
                .replaceAll("[\\s.,:;\\-]+$", "")
                .replaceAll("^[\\s.,:;\\-]+", "")
                .replaceAll("\\s{2,}", " ")
                .trim();

        if (note.length() >= 12) {
            ContactAdapter.Entry n = new ContactAdapter.Entry(ContactAdapter.TYPE_NOTE);
            n.title = "More information";
            n.value = note;
            entries.add(n);
        }

        return entries;
    }

    /**
     * Parses the About Us content into a rich list of entries:
     *  - Always starts with a hero header card (app logo, name, tagline, version)
     *  - Detects section headings (HTML headings or short title-case lines) and
     *    groups the following paragraphs into section cards
     *  - Detects bullet points (-, •, *, "1.") as feature rows
     */
    private List<AboutAdapter.Entry> buildAboutEntries(String raw) {
        List<AboutAdapter.Entry> entries = new ArrayList<>();

        AboutAdapter.Entry header = new AboutAdapter.Entry(AboutAdapter.TYPE_HEADER);
        header.appName = "GenZ Talks";
        header.tagline = "Where voices connect and moments matter.";
        header.version = getVersionLabel();
        entries.add(header);

        String source = raw == null ? "" : raw;

        // Normalise HTML into line-based plain text that preserves headings and list items as markers.
        String normalised;
        if (source.contains("<") && source.contains(">")) {
            String tmp = source
                    .replaceAll("(?i)<br\\s*/?>", "\n")
                    .replaceAll("(?i)</(p|div|li|h[1-6])>", "\n")
                    .replaceAll("(?i)<(h[1-6])[^>]*>", "##")
                    .replaceAll("(?i)<li[^>]*>", "• ");
            normalised = Html.fromHtml(tmp, Html.FROM_HTML_MODE_LEGACY).toString();
        } else {
            normalised = source;
        }

        normalised = normalised.replace("\u00A0", " ").replaceAll("[ \\t]+", " ").trim();

        String[] rawLines = normalised.split("\\r?\\n");

        // Collapse into logical blocks separated by blank lines.
        List<String> blocks = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String line : rawLines) {
            String trimmed = line == null ? "" : line.trim();
            if (trimmed.isEmpty()) {
                if (current.length() > 0) {
                    blocks.add(current.toString().trim());
                    current.setLength(0);
                }
            } else {
                if (current.length() > 0) current.append('\n');
                current.append(trimmed);
            }
        }
        if (current.length() > 0) blocks.add(current.toString().trim());

        Pattern bulletPat = Pattern.compile("^\\s*(?:[•\\-*]|\\d+[.)])\\s+(.+)$");

        String currentTitle = "About this app";
        StringBuilder currentBody = new StringBuilder();
        List<String> currentFeatures = new ArrayList<>();

        for (String block : blocks) {
            boolean isExplicitHeading = block.startsWith("##");
            String heading = null;

            if (isExplicitHeading) {
                heading = block.replaceFirst("^##+\\s*", "").trim();
            } else if (looksLikeHeading(block)) {
                heading = block.trim();
            }

            if (heading != null && !heading.isEmpty()) {
                flushAboutSection(entries, currentTitle, currentBody, currentFeatures);
                currentTitle = heading;
                continue;
            }

            // Check whether the block is mostly bullet points
            String[] innerLines = block.split("\\r?\\n");
            boolean bulletBlock = innerLines.length > 0;
            List<String> bulletItems = new ArrayList<>();
            for (String il : innerLines) {
                Matcher m = bulletPat.matcher(il);
                if (m.matches()) {
                    bulletItems.add(m.group(1).trim());
                } else if (!il.trim().isEmpty()) {
                    bulletBlock = false;
                    break;
                }
            }

            if (bulletBlock && !bulletItems.isEmpty()) {
                currentFeatures.addAll(bulletItems);
            } else {
                if (currentBody.length() > 0) currentBody.append("\n\n");
                currentBody.append(block);
            }
        }

        flushAboutSection(entries, currentTitle, currentBody, currentFeatures);

        // Fallback: if the raw content produced nothing (empty API), still show a friendly description.
        boolean hasContent = false;
        for (int i = 1; i < entries.size(); i++) {
            AboutAdapter.Entry e = entries.get(i);
            if ((e.body != null && !e.body.trim().isEmpty())
                    || (e.title != null && !e.title.trim().isEmpty())) {
                hasContent = true;
                break;
            }
        }
        if (!hasContent) {
            AboutAdapter.Entry fallback = new AboutAdapter.Entry(AboutAdapter.TYPE_SECTION);
            fallback.title = "About this app";
            fallback.iconRes = R.drawable.ic_info;
            fallback.body = "GenZ Talks is a modern social space built for the next generation — "
                    + "connect with friends, share your moments, and join conversations that matter.";
            entries.add(fallback);
        }

        return entries;
    }

    private void flushAboutSection(List<AboutAdapter.Entry> out,
                                   String title,
                                   StringBuilder body,
                                   List<String> features) {
        String bodyText = body.toString().trim();
        if (!bodyText.isEmpty() || (title != null && !title.isEmpty() && features.isEmpty())) {
            AboutAdapter.Entry section = new AboutAdapter.Entry(AboutAdapter.TYPE_SECTION);
            section.title = title;
            section.iconRes = iconForSectionTitle(title);
            section.body = bodyText;
            out.add(section);
        }
        for (String feature : features) {
            AboutAdapter.Entry f = new AboutAdapter.Entry(AboutAdapter.TYPE_FEATURE);
            f.iconRes = R.drawable.ic_sparkle;
            f.body = feature;
            out.add(f);
        }
        body.setLength(0);
        features.clear();
    }

    private boolean looksLikeHeading(String block) {
        if (block == null) return false;
        if (block.contains("\n")) return false;
        String t = block.trim();
        if (t.isEmpty() || t.length() > 48) return false;
        char last = t.charAt(t.length() - 1);
        if (last == '.' || last == '!' || last == '?' || last == ',' || last == ':') return false;
        // A heading should not contain typical sentence connectors
        if (t.contains(" and ") || t.contains(" or ") || t.contains(" with ")) return false;
        int wordCount = t.split("\\s+").length;
        return wordCount <= 6;
    }

    private int iconForSectionTitle(String title) {
        if (title == null) return R.drawable.ic_info;
        String t = title.toLowerCase();
        if (t.contains("mission") || t.contains("vision") || t.contains("values")) return R.drawable.ic_sparkle;
        if (t.contains("feature") || t.contains("offer") || t.contains("what you")) return R.drawable.ic_sparkle;
        if (t.contains("story") || t.contains("who we")) return R.drawable.support;
        return R.drawable.ic_info;
    }

    private String getVersionLabel() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            if (info != null && info.versionName != null && !info.versionName.isEmpty()) {
                return "v" + info.versionName;
            }
        } catch (PackageManager.NameNotFoundException ignored) {
        }
        return "";
    }

    private void loadPage(){

        viewModel.pages(slug).observe(this, resource -> {

            switch (resource.status){

                case LOADING:

                    progressBar.setVisibility(View.VISIBLE);
                    break;

                case SUCCESS:

                    progressBar.setVisibility(View.GONE);

                    if(resource.data != null && resource.data.getPageData()!=null){

                        pageData page = resource.data.getPageData();

                        txt.setText(page.getTitle());

                        if ("Contact Us".equalsIgnoreCase(page.getTitle())) {
                            dots.setVisibility(View.VISIBLE);
                        } else {
                            dots.setVisibility(View.GONE);
                        }

                        boolean isFaq = "faq".equalsIgnoreCase(slug)
                                || (page.getTitle() != null && page.getTitle().toLowerCase().contains("faq"))
                                || (page.getTitle() != null && page.getTitle().toLowerCase().contains("frequently"));

                        boolean isContact = "contact-us".equalsIgnoreCase(slug)
                                || "contact".equalsIgnoreCase(slug)
                                || (page.getTitle() != null && page.getTitle().toLowerCase().contains("contact"));

                        boolean isAbout = "about-us".equalsIgnoreCase(slug)
                                || "about".equalsIgnoreCase(slug)
                                || (page.getTitle() != null && page.getTitle().toLowerCase().contains("about"));

                        List<FaqAdapter.FaqItem> faqItems = isFaq ? parseFaq(page.getContent()) : null;

                        if (isFaq && faqItems != null && !faqItems.isEmpty()) {
                            recyclerView.setAdapter(new FaqAdapter(faqItems));
                        } else if (isContact) {
                            List<ContactAdapter.Entry> contactEntries = buildContactEntries(page.getContent());
                            recyclerView.setAdapter(new ContactAdapter(contactEntries));
                        } else if (isAbout) {
                            List<AboutAdapter.Entry> aboutEntries = buildAboutEntries(page.getContent());
                            recyclerView.setAdapter(new AboutAdapter(aboutEntries));
                        } else {
                            List<pageData> list = new ArrayList<>();
                            list.add(page);
                            adapter = new PagesAdapter(list);
                            recyclerView.setAdapter(adapter);
                        }
                    }

                    break;

                case ERROR:

                    progressBar.setVisibility(View.GONE);

                    Toast.makeText(this, resource.message, Toast.LENGTH_SHORT).show();
                    break;
            }

        });
    }
}