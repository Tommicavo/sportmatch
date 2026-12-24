package com.epicode.sportmatch.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "sports")
public class Sport {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false, unique = true, length = 50)
	private String label;

	@OneToMany(mappedBy = "sport", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<SportFormat> formats = new ArrayList<>();

	protected Sport() {
	}

	public Sport(String label) {
		this.label = label;
	}

	public void addFormat(String formatLabel, int playersPerTeam, boolean drawAllowed) {
		formats.add(new SportFormat(formatLabel, playersPerTeam, drawAllowed, this));
	}

	public UUID getId() {
		return id;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public List<SportFormat> getFormats() {
		return formats;
	}
}
