package com.findducky.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.findducky.model.SourceKind;
import com.findducky.model.TrackedSource;

import java.util.ArrayList;
import java.util.List;

public class SourceAdapter extends BaseAdapter {
    private final Context context;
    private final List<TrackedSource> allSources = new ArrayList<>();
    private SourceKind filter = SourceKind.BLUETOOTH;

    public SourceAdapter(Context context) {
        this.context = context;
    }

    public void setFilter(SourceKind filter) {
        this.filter = filter;
        notifyDataSetChanged();
    }

    public void setSources(List<TrackedSource> sources) {
        allSources.clear();
        if (sources != null) {
            allSources.addAll(sources);
        }
        notifyDataSetChanged();
    }

    public TrackedSource getSource(int position) {
        return filtered().get(position);
    }

    @Override
    public int getCount() {
        return filtered().size();
    }

    @Override
    public Object getItem(int position) {
        return getSource(position);
    }

    @Override
    public long getItemId(int position) {
        return getSource(position).id.hashCode();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        TrackedSource source = getSource(position);
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(28, 22, 28, 22);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(context);
        title.setText(source.name);
        title.setTextColor(Color.rgb(238, 244, 241));
        title.setTextSize(18f);
        title.setSingleLine(true);

        TextView detail = new TextView(context);
        detail.setText(source.kind.name() + "  " + source.rssi + " dBm  " + source.id.replace(source.kind.name() + ":", ""));
        detail.setTextColor(Color.rgb(160, 170, 166));
        detail.setTextSize(13f);
        detail.setSingleLine(true);

        row.addView(title);
        row.addView(detail);
        return row;
    }

    private List<TrackedSource> filtered() {
        List<TrackedSource> filtered = new ArrayList<>();
        for (TrackedSource source : allSources) {
            if (source.kind == filter) {
                filtered.add(source);
            }
        }
        return filtered;
    }
}

