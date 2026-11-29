package com.joas.library_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BookRequest(
	@NotBlank(message="O título é obrigatório")
	@Size(max=150, message="O título dve ter no máximo 150  caracteres")
	String title,

	@NotBlank(message="O título é obrigatório")
	@Size(max=100, message="O autor deve ter no máximo 100  caracteres")
	String author,
	
	@NotBlank(message="A categoria é obrigatório")
	@Size(max=50, message="A categoria deve ter no máximo 50  caracteres")
	String category) {
	
}
