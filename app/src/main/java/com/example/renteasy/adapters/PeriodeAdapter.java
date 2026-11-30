package com.example.renteasy.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.renteasy.R;
import com.example.renteasy.models.PeriodeIndisponible;

import java.util.List;

public class PeriodeAdapter extends RecyclerView.Adapter<PeriodeAdapter.PeriodeViewHolder> {

    public interface OnPeriodeDeleteListener {
        void onDeletePeriode(PeriodeIndisponible periode, int position);
    }

    private final Context context;
    private final List<PeriodeIndisponible> periodeList;
    private final OnPeriodeDeleteListener listener;

    public PeriodeAdapter(Context context, List<PeriodeIndisponible> periodeList, OnPeriodeDeleteListener listener) {
        this.context = context;
        this.periodeList = periodeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PeriodeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_periode, parent, false);
        return new PeriodeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PeriodeViewHolder holder, int position) {
        PeriodeIndisponible p = periodeList.get(position);
        holder.tvDates.setText("Du " + p.getDateDebut() + " au " + p.getDateFin());
        holder.tvMotif.setText(p.getMotif());

        holder.btnSupprimer.setOnClickListener(v ->
                listener.onDeletePeriode(p, holder.getAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return periodeList.size();
    }

    static class PeriodeViewHolder extends RecyclerView.ViewHolder {
        TextView tvDates, tvMotif;
        ImageButton btnSupprimer;

        public PeriodeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDates = itemView.findViewById(R.id.tvPeriodeDates);
            tvMotif = itemView.findViewById(R.id.tvPeriodeMotif);
            btnSupprimer = itemView.findViewById(R.id.btnSupprimerPeriode);
        }
    }
}