package com.example.renteasy.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.example.renteasy.R;
import com.example.renteasy.models.PeriodeIndisponible;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class PeriodeIndisponibleAdapter extends BaseAdapter {

    private final Context context;
    private final List<PeriodeIndisponible> periodes;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    public PeriodeIndisponibleAdapter(Context context, List<PeriodeIndisponible> periodes) {
        this.context = context;
        this.periodes = periodes;
    }

    @Override
    public int getCount() {
        return periodes.size();
    }

    @Override
    public Object getItem(int position) {
        return periodes.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View row = convertView;
        if (row == null) {
            row = LayoutInflater.from(context).inflate(R.layout.item_periode, parent, false);
        }

        TextView tvDates = row.findViewById(R.id.tvItemPeriodeDates);
        TextView tvMotif = row.findViewById(R.id.tvItemPeriodeMotif);

        PeriodeIndisponible item = periodes.get(position);
        tvDates.setText(sdf.format(item.getDateDebut()) + " - " + sdf.format(item.getDateFin()));
        tvMotif.setText(item.getMotif());

        return row;
    }
}