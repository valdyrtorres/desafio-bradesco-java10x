package service;

import database.dao.DirecaoDAO;
import database.dao.OrigemDAO;
import database.dao.ProcessoTabelaDAO;
import database.dao.ReplicacaoProcessoDAO;
import database.model.TB_REPLICACAO_DIRECAO;
import database.model.TB_REPLICACAO_PROCESSO;
import database.model.TB_REPLICACAO_PROCESSO_TABELA;

import java.sql.*;
import java.util.ArrayList;

public class ReplicacaoExecutar {

    private Connection connControle;
    private Connection connOrigem;
    private Connection connDestino;

    public ReplicacaoExecutar(Connection connControle) {
        this.connControle = connControle;
        System.out.println("Replicação Iniciada. Acompanhe pelo console ou log");
        ReplicacaoIniciar();
        System.out.println("Replicação Finalizada. Aguardando inicio da próxima replicação");
    }

    private void ReplicacaoIniciar() {

        ReplicacaoProcessoDAO processo = null;

        try {
            processo = new ReplicacaoProcessoDAO(connControle);

            ArrayList<TB_REPLICACAO_PROCESSO> arlProcessos = processo.selectAll();
            if (arlProcessos != null && !arlProcessos.isEmpty()) {
                for (TB_REPLICACAO_PROCESSO p : arlProcessos) {
                    if (p != null && p.isHabilitado()) {
                        DirecaoDAO direcao = new DirecaoDAO(connControle);
                        ArrayList<TB_REPLICACAO_DIRECAO> arlDirecao = direcao.selectByProcessoHabilitado(p.getId());

                        for (TB_REPLICACAO_DIRECAO d : arlDirecao) {
                            if (d != null && d.isHabilitado()) {
                                connOrigem = DriverManager.getConnection(d.getDirecao_origem(), d.getUsuario_origem(), d.getSenha_origem());
                                if (connOrigem == null) {
                                    System.out.println("Falha ao conectar na origem: " + d.getDirecao_origem());
                                    continue;
                                }

                                connDestino = DriverManager.getConnection(d.getDirecao_destino(), d.getUsuario_destino(), d.getSenha_destino());
                                if (connDestino == null) {
                                    System.out.println("Falha ao conectar no destino: " + d.getDirecao_destino());
                                    continue;
                                }

                                ProcessoTabelaDAO tabela = new ProcessoTabelaDAO(connControle);
                                OrigemDAO daoOrigem = new OrigemDAO(connOrigem);

                                ArrayList<TB_REPLICACAO_PROCESSO_TABELA> arlTabelas = tabela.selectByProcessoHabilitado(p.getId());
                                for (TB_REPLICACAO_PROCESSO_TABELA t : arlTabelas) {
                                    if (t != null && t.isHabilitado()) {
                                        System.out.println("Iniciando replicação da tabela: " + t.getTabela_origem() + " para " + t.getTabela_destino());
                                        System.out.println("Origem: "+d.getDirecao_origem()+" <--> "+d.getDirecao_destino()+" - Tabela: "+t.getTabela_origem());
                                        ResultSet resultado = daoOrigem.selectComandoOrigem(t.getTabela_origem(), t.getDs_where());

                                        if (resultado != null) {
                                            ResultSetMetaData metaData = resultado.getMetaData();
                                            int ln_columns = metaData.getColumnCount();
                                            String insertSQL = insertGet(t.getTabela_destino(), metaData);

                                            connDestino.setAutoCommit(false);
                                            try (PreparedStatement pstInsert = connDestino.prepareStatement(insertSQL)) {
                                                while (resultado.next()) {
                                                    for (int i = 1; i <= ln_columns; i++) {
                                                        pstInsert.setObject(i, resultado.getObject(i));
                                                    }
                                                    pstInsert.addBatch();
                                                }
                                                pstInsert.executeBatch();
                                                System.out.println("Replicação da tabela: " + t.getTabela_origem() + " para " + t.getTabela_destino() + " concluída com sucesso");
                                                connDestino.commit();
                                            } catch (SQLException e) {
                                                System.out.println("DEU PRIMARY KEY. IGNORANDO!!!");
                                            } finally {
                                                connDestino.setAutoCommit(true);
                                                resultado.close();
                                            }
                                        }

                                        System.out.println("Replicação da tabela: " + t.getTabela_origem() + " para " + t.getTabela_destino() + " concluída");
                                    } else {
                                        System.out.println("Nenhuma Tabela habilitada para replicar: " + t.getTabela_origem());
                                    }
                                }

                            } else {
                                System.out.println("Nenhuma direção habilitada para replicar...");
                            }
                        }

                    } else {
                        System.out.println("Nenhum processo habilitado ...");
                    }
                }
            } else {
                    System.out.println("Nenhum processo de replicação encontrado");
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private String insertGet(String tabela_destino, ResultSetMetaData metaData) throws SQLException {

        String ls_column = "", ls_value = "";

        for(int ln_1 = 0; ln_1 < metaData.getColumnCount(); ls_column += metaData.getColumnName(++ln_1) + " ,"
                + "\n", ls_value += " ? ," + "\n");

        return "insert into " + tabela_destino + " (" + ls_column.substring(0, ls_column.length() - 2) + ") values (" + ls_value.substring(0, ls_value.length() - 2) + ")";
    }
}
