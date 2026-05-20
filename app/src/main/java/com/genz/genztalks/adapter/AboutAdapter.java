package com.genz.genztalks.adapter;

import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;

import java.util.List;

public class AboutAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int TYPE_HEADER = 0;
    public static final int TYPE_SECTION = 1;
    public static final int TYPE_FEATURE = 2;

    public static class Entry {
        public final int type;
        public String title;
        public String body;
        public String appName;
        public String tagline;
        public String version;
        public int iconRes;

        public Entry(int type) {
            this.type = type;
        }
    }

    private final List<Entry> entries;

    public AboutAdapter(List<Entry> entries) {
        this.entries = entries;
    }

    @Override
    public int getItemViewType(int position) {
        return entries.get(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case TYPE_HEADER:
                return new HeaderVH(inflater.inflate(R.layout.item_about_header, parent, false));
            case TYPE_FEATURE:
                return new FeatureVH(inflater.inflate(R.layout.item_about_feature, parent, false));
            case TYPE_SECTION:
            default:
                return new SectionVH(inflater.inflate(R.layout.item_about_section, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Entry entry = entries.get(position);

        if (holder instanceof HeaderVH) {
            HeaderVH h = (HeaderVH) holder;
            if (entry.appName != null && !entry.appName.isEmpty()) {
                h.name.setText(entry.appName);
            }
            if (entry.tagline != null && !entry.tagline.isEmpty()) {
                h.tagline.setText(entry.tagline);
            }
            if (entry.version != null && !entry.version.isEmpty()) {
                h.version.setText(entry.version);
                h.version.setVisibility(View.VISIBLE);
            } else {
                h.version.setVisibility(View.GONE);
            }
        } else if (holder instanceof SectionVH) {
            SectionVH s = (SectionVH) holder;
            if (entry.title != null && !entry.title.isEmpty()) {
                s.title.setText(entry.title);
                s.header.setVisibility(View.VISIBLE);
            } else {
                s.header.setVisibility(View.GONE);
            }
            if (entry.iconRes != 0) {
                s.icon.setImageResource(entry.iconRes);
            }
            s.body.setText(renderHtml(entry.body));
            s.body.setMovementMethod(LinkMovementMethod.getInstance());
        } else if (holder instanceof FeatureVH) {
            FeatureVH f = (FeatureVH) holder;
            f.text.setText(renderHtml(entry.body));
            if (entry.iconRes != 0) {
                f.icon.setImageResource(entry.iconRes);
            }
        }
    }

    private CharSequence renderHtml(String raw) {
        if (raw == null) return "";
        if (raw.contains("<") && raw.contains(">")) {
            return Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY);
        }
        return raw;
    }

    @Override
    public int getItemCount() {
        return entries == null ? 0 : entries.size();
    }

    static class HeaderVH extends RecyclerView.ViewHolder {
        TextView name, tagline, version;
        HeaderVH(@NonNull View v) {
            super(v);
            name = v.findViewById(R.id.aboutAppName);
            tagline = v.findViewById(R.id.aboutTagline);
            version = v.findViewById(R.id.aboutVersion);
        }
    }

    static class SectionVH extends RecyclerView.ViewHolder {
        View header;
        ImageView icon;
        TextView title, body;
        SectionVH(@NonNull View v) {
            super(v);
            header = v.findViewById(R.id.aboutSectionHeader);
            icon = v.findViewById(R.id.aboutSectionIcon);
            title = v.findViewById(R.id.aboutSectionTitle);
            body = v.findViewById(R.id.aboutSectionBody);
        }
    }

    static class FeatureVH extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView text;
        FeatureVH(@NonNull View v) {
            super(v);
            icon = v.findViewById(R.id.aboutFeatureIcon);
            text = v.findViewById(R.id.aboutFeatureText);
        }
    }
}
