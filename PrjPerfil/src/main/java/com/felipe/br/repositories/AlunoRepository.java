package com.felipe.br.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.felipe.br.entities.Aluno;

public interface AlunoRepository extends JpaRepository<Aluno, Long> {

}
