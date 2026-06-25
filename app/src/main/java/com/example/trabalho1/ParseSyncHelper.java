package com.example.trabalho1;

import android.app.Activity;
import android.content.Context;
import android.widget.Toast;

import com.parse.DeleteCallback;
import com.parse.FindCallback;
import com.parse.ParseException;
import com.parse.ParseQuery;
import com.parse.SaveCallback;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Helper para sincronização de chamados com o Back4App (Parse Cloud).
 * Agora usa o parseObjectId armazenado localmente para buscas determinísticas.
 */
public class ParseSyncHelper {

    private final Context context;

    public ParseSyncHelper(Context context) {
        this.context = context;
    }

    /**
     * Salva um chamado no Back4App.
     * Após salvar com sucesso, chama o callback com o objectId gerado pelo Parse.
     */
    public void saveChamadoToCloud(Chamado chamado, String imageFileName,
                                   final OnCloudSaveListener listener) {
        try {
            ChamadoParse chamadoParse = new ChamadoParse();
            chamadoParse.setTitulo(chamado.getTitulo());
            chamadoParse.setDescricao(chamado.getDescricao());
            chamadoParse.setLocal(chamado.getLocal());
            chamadoParse.setStatus(StatusConstants.ABERTO);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            chamadoParse.setDataCadastro(sdf.format(new Date()));

            if (imageFileName != null && !imageFileName.isEmpty()) {
                chamadoParse.setImageFileName(imageFileName);
            }

            chamadoParse.saveInBackground(new SaveCallback() {
                @Override
                public void done(ParseException e) {
                    if (e == null) {
                        String objectId = chamadoParse.getObjectId();
                        if (listener != null) {
                            listener.onSuccess(objectId);
                        }
                    } else {
                        if (listener != null) {
                            listener.onError(e.getMessage());
                        }
                    }
                }
            });
        } catch (Exception e) {
            if (listener != null) {
                listener.onError(e.getMessage());
            }
        }
    }

    /**
     * Sobrecarga sem callback para compatibilidade (usa Toast para feedback).
     */
    public void saveChamadoToCloud(Chamado chamado, String imageFileName) {
        saveChamadoToCloud(chamado, imageFileName, new OnCloudSaveListener() {
            @Override
            public void onSuccess(String objectId) {
                showToast("Chamado sincronizado com a nuvem!");
            }

            @Override
            public void onError(String error) {
                showToast("Erro ao sincronizar: " + error);
            }
        });
    }

    /**
     * Atualiza o status de um chamado no Back4App usando o objectId armazenado.
     */
    public void updateChamadoInCloud(String parseObjectId, final String status) {
        if (parseObjectId == null || parseObjectId.isEmpty()) {
            showToast("Chamado não possui ID na nuvem para atualizar.");
            return;
        }

        try {
            ParseQuery<ChamadoParse> query = ParseQuery.getQuery(ChamadoParse.class);
            query.whereEqualTo("objectId", parseObjectId);

            query.findInBackground(new FindCallback<ChamadoParse>() {
                @Override
                public void done(List<ChamadoParse> objects, ParseException e) {
                    if (e == null && objects != null && !objects.isEmpty()) {
                        ChamadoParse chamadoParse = objects.get(0);
                        chamadoParse.setStatus(status);
                        chamadoParse.saveInBackground(new SaveCallback() {
                            @Override
                            public void done(ParseException saveE) {
                                if (saveE == null) {
                                    showToast("Status atualizado na nuvem!");
                                } else {
                                    showToast("Erro ao atualizar status: " + saveE.getMessage());
                                }
                            }
                        });
                    } else {
                        if (e != null) {
                            showToast("Erro ao buscar chamado: " + e.getMessage());
                        } else {
                            showToast("Chamado não encontrado na nuvem.");
                        }
                    }
                }
            });
        } catch (Exception e) {
            showToast("Erro ao atualizar no cloud: " + e.getMessage());
        }
    }

    /**
     * Remove um chamado do Back4App pelo seu objectId.
     */
    public void deleteChamadoFromCloud(String parseObjectId) {
        if (parseObjectId == null || parseObjectId.isEmpty()) {
            showToast("Chamado não possui ID na nuvem para remover.");
            return;
        }

        try {
            ParseQuery<ChamadoParse> query = ParseQuery.getQuery(ChamadoParse.class);
            query.whereEqualTo("objectId", parseObjectId);

            query.findInBackground(new FindCallback<ChamadoParse>() {
                @Override
                public void done(List<ChamadoParse> objects, ParseException e) {
                    if (e == null && objects != null && !objects.isEmpty()) {
                        ChamadoParse chamadoParse = objects.get(0);
                        chamadoParse.deleteInBackground(new DeleteCallback() {
                            @Override
                            public void done(ParseException deleteE) {
                                if (deleteE == null) {
                                    showToast("Chamado removido da nuvem!");
                                } else {
                                    showToast("Erro ao remover da nuvem: " + deleteE.getMessage());
                                }
                            }
                        });
                    } else {
                        if (e != null) {
                            showToast("Erro ao buscar chamado: " + e.getMessage());
                        } else {
                            showToast("Chamado não encontrado na nuvem.");
                        }
                    }
                }
            });
        } catch (Exception e) {
            showToast("Erro ao deletar no cloud: " + e.getMessage());
        }
    }

    /**
     * Exibe um Toast de forma segura na UI thread.
     * Aceita tanto Activity quanto Application context.
     */
    private void showToast(final String message) {
        if (context instanceof Activity) {
            ((Activity) context).runOnUiThread(() ->
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show());
        } else {
            // Se não for Activity, usa o application context diretamente
            // (Toast com application context funciona normalmente)
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Callback para receber o resultado da operação de save.
     */
    public interface OnCloudSaveListener {
        void onSuccess(String parseObjectId);
        void onError(String errorMessage);
    }
}
