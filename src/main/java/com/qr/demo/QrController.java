package com.qr.demo;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

@RestController
class QrController {

	@GetMapping(value = "/qr", produces = MediaType.IMAGE_PNG_VALUE)
	ResponseEntity<byte[]> generateQr(@RequestParam("cedula") String cedula) {
		if (cedula == null || cedula.isBlank()) {
			return ResponseEntity.badRequest().body(null);
		}

		String redirectUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
			.path("/redirect/{cedula}")
			.buildAndExpand(cedula)
			.toUriString();

		try {
			byte[] image = createQrPng(redirectUrl, 300, 300);
			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.IMAGE_PNG);
			headers.setCacheControl("no-store");
			return new ResponseEntity<>(image, headers, HttpStatus.OK);
		} catch (WriterException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}

	@GetMapping("/redirect/{cedula}")
	ResponseEntity<Void> redirect(@PathVariable String cedula) {
		String externalUrl = "https://example.com/consulta?cedula=" + URLEncoder.encode(cedula, StandardCharsets.UTF_8);
		return ResponseEntity.status(HttpStatus.FOUND)
			.location(URI.create(externalUrl))
			.build();
	}
	

	private byte[] createQrPng(String data, int width, int height) throws WriterException {
		QRCodeWriter writer = new QRCodeWriter();
		BitMatrix bitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, width, height);

		try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
			MatrixToImageWriter.writeToStream(bitMatrix, "PNG", out);
			return out.toByteArray();
		} catch (Exception e) {
			// WriterException admite causa pero no mensaje+causa.
			throw new WriterException(e);
		}
	}
}
