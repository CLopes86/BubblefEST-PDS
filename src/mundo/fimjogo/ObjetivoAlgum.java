package mundo.fimjogo;


import java.util.ArrayList;
import java.util.List;

import mundo.Mundo;

/**
 * Grupo de objetivos em que basta UM ser atingido (lógica OU).
 * Usado para os objetivos de DERROTA: perde-se logo que
 * qualquer um dos objetivos de derrota do nível aconteça
 * (ex.: acabaram as jogadas OU acabou o tempo).
 *
 * É um COMPOSTO do padrão Composite.
 */
public class ObjetivoAlgum implements Objetivo {
	
	private List<Objetivo> objetivos = new ArrayList<>();
	
	public void add(Objetivo o) {
		objetivos.add(o);
	}

	@Override
	public boolean atingido(Mundo m) {
		// TODO Auto-generated method stub
		for(Objetivo o : objetivos) {
			if (o.atingido(m))
				return true;
		}
		return false;
	}

}
