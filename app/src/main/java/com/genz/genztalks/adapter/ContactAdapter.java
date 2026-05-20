package com.genz.genztalks.adapter;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.genz.genztalks.R;

import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static final int TYPE_HEADER = 0;
    public static final int TYPE_ACTION = 1;
    public static final int TYPE_NOTE = 2;

    public static final int ACTION_EMAIL = 1;
    public static final int ACTION_PHONE = 2;
    public static final int ACTION_URL = 3;

    public static class Entry {
        public final int type;
        public String title;
        public String subtitle;
        public String value;
        public int iconRes;
        public int actionKind;

        public Entry(int type) {
            this.type = type;
        }
    }

    private final List<Entry> entries;

    public ContactAdapter(List<Entry> entries) {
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
                return new HeaderVH(inflater.inflate(R.layout.item_contact_header, parent, false));
            case TYPE_NOTE:
                return new NoteVH(inflater.inflate(R.layout.item_contact_note, parent, false));
            case TYPE_ACTION:
            default:
                return new ActionVH(inflater.inflate(R.layout.item_contact_action, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Entry entry = entries.get(position);

        if (holder instanceof HeaderVH) {
            HeaderVH h = (HeaderVH) holder;
            if (entry.title != null && !entry.title.isEmpty()) {
                h.title.setText(entry.title);
            }
            if (entry.subtitle != null && !entry.subtitle.isEmpty()) {
                h.subtitle.setText(entry.subtitle);
            }
        } else if (holder instanceof NoteVH) {
            NoteVH n = (NoteVH) holder;
            if (entry.title != null && !entry.title.isEmpty()) {
                n.title.setText(entry.title);
                n.title.setVisibility(View.VISIBLE);
            } else {
                n.title.setVisibility(View.GONE);
            }
            n.text.setText(entry.value == null ? "" : entry.value);
            n.text.setMovementMethod(LinkMovementMethod.getInstance());
        } else if (holder instanceof ActionVH) {
            ActionVH a = (ActionVH) holder;
            a.label.setText(entry.title == null ? "" : entry.title);
            a.value.setText(entry.value == null ? "" : entry.value);
            if (entry.iconRes != 0) {
                a.icon.setImageResource(entry.iconRes);
            }

            View.OnClickListener primary = v -> launch(v.getContext(), entry);
            a.card.setOnClickListener(primary);
            a.copy.setOnClickListener(v -> {
                Context ctx = v.getContext();
                ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null && entry.value != null) {
                    cm.setPrimaryClip(ClipData.newPlainText(entry.title, entry.value));
                    Toast.makeText(ctx, "Copied", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void launch(Context ctx, Entry entry) {
        if (entry.value == null || entry.value.isEmpty()) return;
        try {
            Intent intent;
            switch (entry.actionKind) {
                case ACTION_EMAIL:
                    intent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + entry.value.trim()));
                    break;
                case ACTION_PHONE:
                    intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + entry.value.replaceAll("\\s+", "")));
                    break;
                case ACTION_URL: {
                    String url = entry.value.trim();
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        url = "https://" + url;
                    }
                    intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    break;
                }
                default:
                    return;
            }
            ctx.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(ctx, "No app available to handle this action", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public int getItemCount() {
        return entries == null ? 0 : entries.size();
    }

    static class HeaderVH extends RecyclerView.ViewHolder {
        TextView title, subtitle;
        HeaderVH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.contactHeroTitle);
            subtitle = v.findViewById(R.id.contactHeroSubtitle);
        }
    }

    static class ActionVH extends RecyclerView.ViewHolder {
        View card;
        ImageView icon, copy;
        TextView label, value;
        ActionVH(@NonNull View v) {
            super(v);
            card = v.findViewById(R.id.contactActionCard);
            icon = v.findViewById(R.id.contactActionIcon);
            copy = v.findViewById(R.id.contactActionCopy);
            label = v.findViewById(R.id.contactActionLabel);
            value = v.findViewById(R.id.contactActionValue);
        }
    }

    static class NoteVH extends RecyclerView.ViewHolder {
        TextView title, text;
        NoteVH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.contactNoteTitle);
            text = v.findViewById(R.id.contactNoteText);
        }
    }

    @SuppressWarnings("unused")
    private static CharSequence renderHtml(String raw) {
        if (raw == null) return "";
        if (raw.contains("<") && raw.contains(">")) {
            return Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY);
        }
        return raw;
    }
}
