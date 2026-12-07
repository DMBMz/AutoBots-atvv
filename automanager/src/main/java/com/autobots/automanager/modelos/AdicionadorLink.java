package com.autobots.automanager.modelos;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public interface AdicionadorLink<T> {
	public void adicionarLink(List<T> lista);
	public void adicionarLink(T objeto);

	default void adicionarLink(Set<T> lista) {
		if (lista != null && !lista.isEmpty()) {
			adicionarLink(new ArrayList<>(lista));
		}
	}
}
