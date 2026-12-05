/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package jogo;

import model.Principal;

/**
 *
 * @author Administrator
 */
public class SessaoJogo {
    private static SessaoJogo instancia;
    private Principal jogadorAtual;

    private SessaoJogo() {}

    public static SessaoJogo getInstance() {
        if (instancia == null) {
            instancia = new SessaoJogo();
        }
        return instancia;
    }

    public Principal getJogadorAtual() {
        return jogadorAtual;
    }

    public void setJogadorAtual(Principal jogadorAtual) {
        this.jogadorAtual = jogadorAtual;
    }

    public void limparSessao() {
        this.jogadorAtual = null;
    }
}
