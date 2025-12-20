package ru.mirea.lyakinda.employeedb;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SuperHeroAdapter extends RecyclerView.Adapter<SuperHeroAdapter.ViewHolder> {

    private List<SuperHero> superheroes;

    public SuperHeroAdapter(List<SuperHero> superheroes) {
        this.superheroes = superheroes;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_superhero, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SuperHero hero = superheroes.get(position);

        holder.tvName.setText(hero.getName());
        holder.tvRealName.setText("Настоящее имя: " + hero.getRealName());
        holder.tvUniverse.setText("Вселенная: " + hero.getUniverse());
        holder.tvPowerLevel.setText(String.valueOf(hero.getPowerLevel()));

        // Изменяем цвет уровня силы
        if (hero.getPowerLevel() >= 90) {
            holder.tvPowerLevel.setTextColor(0xFFD32F2F); // Красный
        } else if (hero.getPowerLevel() >= 70) {
            holder.tvPowerLevel.setTextColor(0xFFF57C00); // Оранжевый
        } else {
            holder.tvPowerLevel.setTextColor(0xFF388E3C); // Зеленый
        }
    }

    @Override
    public int getItemCount() {
        return superheroes.size();
    }

    public void updateData(List<SuperHero> newSuperheroes) {
        superheroes = newSuperheroes;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRealName, tvUniverse, tvPowerLevel;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvRealName = itemView.findViewById(R.id.tvRealName);
            tvUniverse = itemView.findViewById(R.id.tvUniverse);
            tvPowerLevel = itemView.findViewById(R.id.tvPowerLevel);
        }
    }
}