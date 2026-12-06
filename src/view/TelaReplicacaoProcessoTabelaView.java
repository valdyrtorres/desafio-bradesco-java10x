package view;

import database.dao.ProcessoTabelaDAO;
import database.dao.ReplicacaoProcessoDAO;
import database.model.TB_REPLICACAO_PROCESSO;
import database.model.TB_REPLICACAO_PROCESSO_TABELA;

import javax.swing.*;
import java.sql.Connection;
import java.util.ArrayList;

public class TelaReplicacaoProcessoTabelaView extends JFrame {
    private enum ModoTela { NENHUM, INSERT, UPDATE }
    private ModoTela modo = ModoTela.NENHUM;

    private final Connection conn;
    private final ProcessoTabelaDAO daoTabela;
    private final ReplicacaoProcessoDAO daoProcesso;

    private JTextField txfId;
    private JComboBox<TB_REPLICACAO_PROCESSO> cbProcesso;
    private JTextField txfTabelaOrigem;
    private JTextField txfTabelaDestino;
    private JTextField txfOrdem;
    private JCheckBox chkHabilitado;
    private JTextArea txtWhere;

    private JButton btnSalvar;
    private JButton btnAdicionar;
    private JButton btnBuscar;
    private JButton btnExcluir;

    public TelaReplicacaoProcessoTabelaView(Connection conn) throws Exception {

        this.conn = conn;
        this.daoTabela = new ProcessoTabelaDAO(conn);
        this.daoProcesso = new ReplicacaoProcessoDAO(conn);

        setTitle("TB_REPLICACAO_PROCESSO_TABELA");
        setSize(720, 420);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(null);
        add(panel);

        // BOTÕES TIPO
        btnBuscar = new JButton("BUSCAR");
        btnAdicionar = new JButton("ADICIONAR");
        btnSalvar = new JButton("SALVAR");
        btnExcluir = new JButton("EXCLUIR");

        btnBuscar.setBounds(10, 10, 130, 30);
        btnAdicionar.setBounds(150, 10, 130, 30);
        btnSalvar.setBounds(290, 10, 130, 30);
        btnExcluir.setBounds(430, 10, 130, 30);

        panel.add(btnBuscar);
        panel.add(btnAdicionar);
        panel.add(btnSalvar);
        panel.add(btnExcluir);

        JLabel lblId = new JLabel("ID:");
        lblId.setBounds(10, 70, 140, 25);
        panel.add(lblId);

        txfId = new JTextField();
        txfId.setBounds(160, 70, 220, 25);
        panel.add(txfId);

        JLabel lblProcesso = new JLabel("Processo:");
        lblProcesso.setBounds(10, 105, 140, 25);
        panel.add(lblProcesso);

        cbProcesso = new JComboBox<>();
        cbProcesso.setBounds(160, 105, 520, 25);
        panel.add(cbProcesso);

        JLabel lblTabelaOrigem = new JLabel("Tabela origem:");
        lblTabelaOrigem.setBounds(10, 140, 140, 25);
        panel.add(lblTabelaOrigem);

        txfTabelaOrigem = new JTextField();
        txfTabelaOrigem.setBounds(160, 140, 520, 25);
        panel.add(txfTabelaOrigem);

        // TABELA DESTINO
        JLabel lblTabelaDestino = new JLabel("Tabela destino:");
        lblTabelaDestino.setBounds(10, 175, 140, 25);
        panel.add(lblTabelaDestino);

        txfTabelaDestino = new JTextField();
        txfTabelaDestino.setBounds(160, 175, 520, 25);
        panel.add(txfTabelaDestino);

        // ORDEM
        JLabel lblOrdem = new JLabel("Ordem:");
        lblOrdem.setBounds(10, 210, 140, 25);
        panel.add(lblOrdem);

        txfOrdem = new JTextField();
        txfOrdem.setBounds(160, 210, 220, 25);
        panel.add(txfOrdem);

        // Habilitado
        JLabel lblHabilitado = new JLabel("HABILITADO:");
        lblHabilitado.setBounds(10, 245, 140, 25);
        panel.add(lblHabilitado);

        chkHabilitado = new JCheckBox("Sim");
        chkHabilitado.setBounds(160, 245, 80, 25);
        panel.add(chkHabilitado);

        // WHERE
        JLabel lblWhere = new JLabel("DS_Where:");
        lblWhere.setBounds(10, 280, 140, 25);
        panel.add(lblWhere);

        txtWhere = new JTextArea();
        JScrollPane scrollWhere = new JScrollPane(txtWhere);
        scrollWhere.setBounds(160, 280, 520, 80);
        panel.add(scrollWhere);

        // Carrega combo de processos
        cbProcesso.removeAllItems();
        ArrayList<TB_REPLICACAO_PROCESSO> processos = daoProcesso.selectAll();
        for (TB_REPLICACAO_PROCESSO p : processos) {
            cbProcesso.addItem(p);
        }

        // ESTADO INICIAL
        txfId.setEnabled(false); // BIGSERIAL
        cbProcesso.setEnabled(false);
        txfTabelaOrigem.setEnabled(false);
        txfTabelaDestino.setEnabled(false);
        txfOrdem.setEnabled(false);
        chkHabilitado.setEnabled(false);
        txtWhere.setEnabled(false);

        btnSalvar.setEnabled(false);
        btnExcluir.setEnabled(false);

        // ====================
        // AÇÕES
        // ====================

        btnAdicionar.addActionListener(e -> {
            modo = ModoTela.INSERT;

            txfId.setText("");
            if (cbProcesso.getItemCount() > 0) cbProcesso.setSelectedIndex(0);

            txfTabelaOrigem.setText("");
            txfTabelaDestino.setText("");
            txfOrdem.setText("");
            chkHabilitado.setSelected(true);
            txtWhere.setText("");

            cbProcesso.setEnabled(true);
            txfTabelaOrigem.setEnabled(true);
            txfTabelaDestino.setEnabled(true);
            txfOrdem.setEnabled(true);
            chkHabilitado.setEnabled(true);
            txtWhere.setEnabled(true);

            btnSalvar.setEnabled(true);
            btnExcluir.setEnabled(false);
        });

        btnSalvar.addActionListener(e -> {
            try {
                if (cbProcesso.getSelectedItem() == null) {
                    JOptionPane.showMessageDialog(this, "Selecione o PROCESSO.");
                    return;
                }

                if(txfTabelaOrigem.getText().trim().isEmpty() || txfTabelaDestino.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Informe a TABELA ORIGEM e TABELA DESTINO.");
                    return;
                }

                if(txfOrdem.getText().trim().isEmpty() || txfTabelaOrigem.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Informe a ORDEM.");
                    return;
                }

                int ordem;
                try {
                    ordem = Integer.parseInt(txfOrdem.getText().trim());
                } catch (NumberFormatException nfe) {
                    JOptionPane.showMessageDialog(this, "Informe um valor numérico para ORDEM.");
                    return;
                }

                TB_REPLICACAO_PROCESSO pSel = (TB_REPLICACAO_PROCESSO) cbProcesso.getSelectedItem();

                TB_REPLICACAO_PROCESSO_TABELA t = new TB_REPLICACAO_PROCESSO_TABELA();
                t.setProcesso_id(pSel.getId());
                t.setTabela_origem(txfTabelaOrigem.getText().trim());
                t.setTabela_destino(txfTabelaDestino.getText().trim());
                t.setOrdem(ordem);
                t.setHabilitado(chkHabilitado.isSelected());
                t.setDs_where(txtWhere.getText().trim());

                if(modo == ModoTela.INSERT) {
                    daoTabela.insert(t);
                    JOptionPane.showMessageDialog(this, "Inserido com sucesso!");
                } else if(modo == ModoTela.UPDATE) {
                    if(txfId.getText().trim().isEmpty()) {
                        JOptionPane.showMessageDialog(this, "ID não carregado para update.");
                        return;
                    }
                    t.setId(Integer.parseInt(txfId.getText()));
                    daoTabela.update(t);
                    JOptionPane.showMessageDialog(this, "Atualizado com sucesso!");
                } else {
                    JOptionPane.showMessageDialog(this, "Clique em ADICIONAR ou BUSCAR antes de salvar");
                    return;
                }

                // trava após salvar
                modo = ModoTela.NENHUM;

                cbProcesso.setEnabled(false);
                txfTabelaOrigem.setEnabled(false);
                txfTabelaDestino.setEnabled(false);
                txfOrdem.setEnabled(false);
                chkHabilitado.setEnabled(false);
                txtWhere.setEnabled(false);

                btnSalvar.setEnabled(false);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage());
            }
        });

        btnExcluir.addActionListener(e -> {
            try {
                if(txfId.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "ID não carregado para exclusão.");
                    return;
                }

                int op = JOptionPane.showConfirmDialog(this, "Confirma a exclusão do registro?", "Excluir",
                        JOptionPane.YES_NO_OPTION);

                if (op != JOptionPane.YES_OPTION) {
                    return;
                }

                long id = Long.parseLong(txfId.getText());
                daoTabela.delete(id);
                JOptionPane.showMessageDialog(this, "Excluído com sucesso!");

                // limpa campos
                modo = ModoTela.NENHUM;

                txfId.setText("");
                if (cbProcesso.getItemCount() > 0) cbProcesso.setSelectedIndex(0);
                txfTabelaOrigem.setText("");
                txfTabelaDestino.setText("");
                txfOrdem.setText("");
                chkHabilitado.setSelected(false);
                txtWhere.setText("");

                cbProcesso.setEnabled(false);
                txfTabelaOrigem.setEnabled(false);
                txfTabelaDestino.setEnabled(false);
                txfOrdem.setEnabled(false);
                chkHabilitado.setEnabled(false);
                txtWhere.setEnabled(false);

                btnSalvar.setEnabled(false);
                btnExcluir.setEnabled(false);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir: " + ex.getMessage());
            }
        });

        btnBuscar.addActionListener(e -> {
            try {
                ConsultaProcessoTabelaDialog dlg = new ConsultaProcessoTabelaDialog(this, daoTabela);
                dlg.setVisible(true);

                TB_REPLICACAO_PROCESSO_TABELA sel = dlg.getSelecionado();
                if (sel == null) {
                    return;
                }

                modo = ModoTela.UPDATE;

                txfId.setText(String.valueOf(sel.getId()));

                txfTabelaOrigem.setText(sel.getTabela_origem());
                txfTabelaDestino.setText(sel.getTabela_destino());
                txfOrdem.setText(String.valueOf(sel.getOrdem()));
                chkHabilitado.setSelected(sel.isHabilitado());
                txtWhere.setText(sel.getDs_where());

                // seleciona processo no combo pelo id
                long pid = sel.getProcesso_id();
                for (int i = 0; i < cbProcesso.getItemCount(); i++) {
                    TB_REPLICACAO_PROCESSO item = cbProcesso.getItemAt(i);
                    if (item != null && item.getId() == pid) {
                        cbProcesso.setSelectedIndex(i);
                        break;
                    }
                }

                cbProcesso.setEnabled(true);
                txfTabelaOrigem.setEnabled(true);
                txfTabelaDestino.setEnabled(true);
                txfOrdem.setEnabled(true);
                chkHabilitado.setEnabled(true);
                txtWhere.setEnabled(true);

                btnSalvar.setEnabled(true);
                btnExcluir.setEnabled(true);

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Erro ao buscar: " + ex.getMessage());
            }
        });


        setContentPane(panel);
    }

}
