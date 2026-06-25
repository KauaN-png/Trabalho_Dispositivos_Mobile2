package com.example.trabalho1;

import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.trabalho1.databinding.ItemChamadoBinding;

import java.io.File;

public class ChamadoAdapter extends ListAdapter<Chamado, ChamadoAdapter.ChamadoViewHolder> {

    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Chamado chamado);
    }

    private static final DiffUtil.ItemCallback<Chamado> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Chamado>() {
                @Override
                public boolean areItemsTheSame(@NonNull Chamado oldItem, @NonNull Chamado newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull Chamado oldItem, @NonNull Chamado newItem) {
                    return oldItem.getTitulo().equals(newItem.getTitulo())
                            && oldItem.getStatus().equals(newItem.getStatus())
                            && oldItem.getLocal().equals(newItem.getLocal())
                            && oldItem.getDataCadastro().equals(newItem.getDataCadastro())
                            && (oldItem.getImagePath() != null
                                ? oldItem.getImagePath().equals(newItem.getImagePath())
                                : newItem.getImagePath() == null);
                }
            };

    public ChamadoAdapter(OnItemClickListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChamadoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChamadoBinding binding = ItemChamadoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ChamadoViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChamadoViewHolder holder, int position) {
        Chamado chamado = getItem(position);
        holder.bind(chamado, listener);
    }

    static class ChamadoViewHolder extends RecyclerView.ViewHolder {
        private final ItemChamadoBinding binding;

        public ChamadoViewHolder(@NonNull ItemChamadoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(final Chamado chamado, final OnItemClickListener listener) {
            binding.tvItemTitulo.setText(chamado.getTitulo());
            binding.tvItemLocal.setText("Local: " + chamado.getLocal());
            binding.tvItemStatus.setText("Status: " + chamado.getStatus());
            binding.tvItemData.setText("Data: " + chamado.getDataCadastro());

            // Carregar foto miniatura se existir
            String imagePath = chamado.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                File imgFile = new File(imagePath);
                if (imgFile.exists()) {
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inSampleSize = 2;
                    binding.ivItemFoto.setImageBitmap(
                            BitmapFactory.decodeFile(imagePath, options));
                    binding.ivItemFoto.setVisibility(View.VISIBLE);
                } else {
                    binding.ivItemFoto.setImageResource(android.R.drawable.ic_menu_gallery);
                    binding.ivItemFoto.setVisibility(View.VISIBLE);
                }
            } else {
                binding.ivItemFoto.setImageResource(android.R.drawable.ic_menu_gallery);
                binding.ivItemFoto.setVisibility(View.VISIBLE);
            }

            // Alterar cor de fundo baseada no status
            int colorRes;
            switch (chamado.getStatus()) {
                case StatusConstants.EM_ANDAMENTO:
                    colorRes = R.color.status_andamento;
                    break;
                case StatusConstants.CONCLUIDO:
                    colorRes = R.color.status_concluido;
                    break;
                default: // Aberto
                    colorRes = R.color.status_aberto;
                    break;
            }

            binding.cardItem.setCardBackgroundColor(
                    ContextCompat.getColor(binding.getRoot().getContext(), colorRes));

            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(chamado);
                }
            });
        }
    }
}
