package com.epicode.sportmatch.services;

import com.epicode.sportmatch.clients.MailgunClient;
import com.epicode.sportmatch.entities.Location;
import com.epicode.sportmatch.entities.Match;
import com.epicode.sportmatch.events.MatchEmailEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionalEventListener;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class NotificationService {

	private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy 'at' HH:mm");

	private final ApplicationEventPublisher eventPublisher;
	private final MailgunClient mailgunClient;

	public NotificationService(ApplicationEventPublisher eventPublisher, MailgunClient mailgunClient) {
		this.eventPublisher = eventPublisher;
		this.mailgunClient = mailgunClient;
	}

	public void notifyMatchFull(Match match) {
		publish(match, "Your match is confirmed", "All the players have joined, see you on the pitch!");
	}

	public void notifyMatchCancelled(Match match) {
		publish(match, "Your match has been cancelled", "We are sorry, this match will not be played.");
	}

	@Async
	@TransactionalEventListener
	public void sendEmails(MatchEmailEvent event) {
		event.recipients().forEach(recipient ->
				mailgunClient.sendEmail(recipient, event.subject(), event.text()));
	}

	private void publish(Match match, String subject, String message) {
		List<String> recipients = match.getMatchPlayers().stream()
				.map(matchPlayer -> matchPlayer.getPlayer().getEmail())
				.toList();
		Location location = match.getPitch().getLocation();
		String text = """
				%s

				Sport: %s %s
				Date: %s
				Pitch: %s, %s, %s
				""".formatted(message, match.getPitch().getSport().getLabel(), match.getFormat().getLabel(),
				match.getDateTime().format(DATE_FORMAT), match.getPitch().getName(), location.getAddress(),
				location.getCity());
		eventPublisher.publishEvent(new MatchEmailEvent(recipients, subject, text));
	}
}
