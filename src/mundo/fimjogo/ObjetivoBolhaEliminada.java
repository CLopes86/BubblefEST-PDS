package mundo.fimjogo;

import java.awt.Point;

import mundo.Mundo;


/**
 * Objetivo de VITÓRIA: rebentar uma bolha numa posição específica
 * (a bolha marcada com o alvo).
 * No ficheiro .nvl aparece como: BOLHA,col,lin
 *
 * É uma FOLHA do padrão Composite.
 */
public class ObjetivoBolhaEliminada implements Objetivo{
	
	 // ATRIBUTO: a posição da bolha alvo na grelha.
    // Atenção: x = coluna, y = linha.
	private Point posicao;
	
	 /**
     * CONSTRUTOR: cria o objetivo e guarda a posição da bolha alvo.
     *
     * @param posicao a posição (coluna, linha) da bolha a rebentar
     */
	public ObjetivoBolhaEliminada(Point posicao) {
		this.posicao = posicao;
	}
	

	 /**
     * O objetivo é atingido quando já não há bolha na posição alvo
     * (foi rebentada, caiu ou foi destruída por uma bomba).
     *
     * @param m o mundo no estado atual
     * @return true se a posição alvo está vazia
     */
	@Override
	public boolean atingido(Mundo m) {
		// m.getGrelha()          → vai buscar a grelha ao mundo
        // .getBolha(posicao)     → devolve a bolha nessa posição (ou null se vazia)
        // == null                → true se não houver lá nenhuma bolha
		return m.getGrelha().getBolha(posicao) == null;
	}

}
