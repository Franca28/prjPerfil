package com.felipe.br.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.felipe.br.entities.Aluno;
import com.felipe.br.repositories.AlunoRepository;

@Service
public class AlunoService {

	@Value("${app.upload.dir}")
	private String uploadDir = "C:\\imgPerfil";

	private final AlunoRepository alunoRepository;

	public AlunoService(AlunoRepository alunoRepository) {
		this.alunoRepository = alunoRepository;
	}

	public Aluno saveAluno(Aluno aluno, MultipartFile foto) throws IOException {
		if (foto != null && !foto.isEmpty()) {
			// Criar nome do arquivo
			String nomeArquivo = System.currentTimeMillis()+"_"+foto.getOriginalFilename();
			
			// Definir o caminho correto do destino do arquivo
			Path caminho = Paths.get(uploadDir, nomeArquivo);
			
			// Caso o diretório não existe
			Files.createDirectories(Paths.get(uploadDir));
			
			// Salvar o arquivo no destino
			Files.write(caminho, foto.getBytes());
			
			// Salvando o nome da foto no Aluno
			aluno.setFoto(nomeArquivo);
		}
		return alunoRepository.save(aluno);
	}
	
	public byte[] loadImage(String nomeArquivo) throws IOException {
		
		Path caminho = Paths.get(uploadDir, nomeArquivo);
		if (!Files.exists(caminho)) {
			throw new RuntimeException("Imagem não encontrada");
		}
		
		return Files.readAllBytes(caminho);
	}

	public Optional<Aluno> getAlunoById(Long id) {
		return alunoRepository.findById(id);
	}

	public List<Aluno> getAllAlunos() {
		return alunoRepository.findAll();
	}
	
	// Deletando Aluno e a imagem
	
	public void deleteAlunoById(Long id) {
		Optional<Aluno> alunoOptional = alunoRepository.findById(id);
		
		if (alunoOptional.isPresent()) {
			Aluno aluno = alunoOptional.get();
			
			if (aluno.getFoto() != null) {
				Path caminho = Paths.get(uploadDir, aluno.getFoto());
				try {
					Files.deleteIfExists(caminho);
				} catch (IOException e) {
					e.printStackTrace(); // Mostra o log sobre o erro
				}
			}
		}
		alunoRepository.deleteById(id);
	}
	
}
