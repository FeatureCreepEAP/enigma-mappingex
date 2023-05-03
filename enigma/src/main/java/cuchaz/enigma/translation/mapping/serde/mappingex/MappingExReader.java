package cuchaz.enigma.translation.mapping.serde.mappingex;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import cuchaz.enigma.ProgressListener;
import cuchaz.enigma.translation.mapping.EntryMapping;
import cuchaz.enigma.translation.mapping.MappingPair;
import cuchaz.enigma.translation.mapping.serde.MappingParseException;
import cuchaz.enigma.translation.mapping.serde.MappingSaveParameters;
import cuchaz.enigma.translation.mapping.serde.MappingsReader;
import cuchaz.enigma.translation.mapping.tree.EntryTree;
import cuchaz.enigma.translation.mapping.tree.HashEntryTree;
import cuchaz.enigma.translation.representation.MethodDescriptor;
import cuchaz.enigma.translation.representation.TypeDescriptor;
import cuchaz.enigma.translation.representation.entry.ClassEntry;
import cuchaz.enigma.translation.representation.entry.FieldEntry;
import cuchaz.enigma.translation.representation.entry.LocalVariableEntry;
import cuchaz.enigma.translation.representation.entry.MethodEntry;
import cuchaz.enigma.utils.I18n;

public class MappingExReader implements MappingsReader{
	public static MappingExReader INSTANCE = new MappingExReader();

	@Override
	public EntryTree<EntryMapping> read(Path path, ProgressListener progress, MappingSaveParameters saveParameters)
			throws MappingParseException, IOException {
		// TODO Auto-generated method stub
	List<String> lines =	Files.readAllLines(path, StandardCharsets.UTF_8);

		EntryTree<EntryMapping> mappings = new HashEntryTree<>();
		lines.remove(0);

		progress.init(lines.size(), I18n.translate("progress.mappings.tiny_file.loading"));

		for (int lineNumber = 0; lineNumber < lines.size(); lineNumber++) {
			progress.step(lineNumber, "");

			String line = lines.get(lineNumber);
			if (line.trim().startsWith("#")) {
				continue;
			}

			try {
				MappingPair<?, EntryMapping> mapping = this.parseLine(line);
				mappings.insert(mapping.getEntry(), mapping.getMapping());
			} catch (Exception e) {
				e.printStackTrace();
				throw new MappingParseException(path, lineNumber, e);
			}
		}

		return mappings;
	
	
	
	
	}
	
	
	
	
	private MappingPair<?, EntryMapping> parseLine(String line) {
		String[] tokens = line.split("¶");

		String key = tokens[0];
		return switch (key) {
			case "Class" -> this.parseClass(tokens);
			case "Var" -> this.parseField(tokens);
			case "Def" -> this.parseMethod(tokens);
			case "Param" -> this.parseArgument(tokens);
			default -> throw new RuntimeException("Unknown token '" + key + "'!");
		};
	}

	private MappingPair<ClassEntry, EntryMapping> parseClass(String[] tokens) {
		ClassEntry obfuscatedEntry = new ClassEntry(tokens[1].replace(".", "/"));
		String mapping = tokens[2];
		if (mapping.indexOf('$') > 0) {
			// inner classes should map to only the final part
			mapping = mapping.substring(mapping.lastIndexOf('$') + 1).replace(".", "/");
		}

		return new MappingPair<>(obfuscatedEntry, new EntryMapping(mapping.replace(".", "/")));
	}

	private MappingPair<FieldEntry, EntryMapping> parseField(String[] tokens) {
String[] original = tokens[1].replace(".", "ª").split("ª");
String clazz = "";
		for (int i = 0; i < original.length - 1; i++) {

		    String addition;
		    if (i == original.length -2) {addition = original[i];}else {addition = original[i]+".";}
			clazz += addition;
		}
		ClassEntry ownerClass = new ClassEntry(clazz.replace(".", "/"));
		TypeDescriptor descriptor = new TypeDescriptor(original[original.length-1].split(":")[1]);
		FieldEntry obfuscatedEntry = new FieldEntry(ownerClass, original[original.length-1].split(":")[0], descriptor);
		String mapping = tokens[2];
		return new MappingPair<>(obfuscatedEntry, new EntryMapping(mapping));
	}

	private MappingPair<MethodEntry, EntryMapping> parseMethod(String[] tokens) {
		
		String[] original = tokens[1].replace(".", "ª").split("ª");
		String clazz = "";
				for (int i = 0; i < original.length - 1; i++) {

				    String addition;
				    if (i == original.length -2) {addition = original[i];}else {addition = original[i]+".";}
					clazz += addition;
				}
				ClassEntry ownerClass = new ClassEntry(clazz.replace(".", "/"));
		
		String def = original[original.length-1];

		MethodDescriptor descriptor = new MethodDescriptor("("+def.replace("(", "€").split("€")[1]);

		MethodEntry obfuscatedEntry = new MethodEntry(ownerClass, def.replace("(", "€").split("€")[0], descriptor);
		String mapping = tokens[2];
		return new MappingPair<>(obfuscatedEntry, new EntryMapping(mapping));
	}

	private MappingPair<LocalVariableEntry, EntryMapping> parseArgument(String[] tokens) {
		String[] original = tokens[3].replace(".", "ª").split("ª");
		String clazz = "";
				for (int i = 0; i < original.length - 1; i++) {

				    String addition;
				    if (i == original.length -2) {addition = original[i];}else {addition = original[i]+".";}
					clazz += addition;
				}
				ClassEntry ownerClass = new ClassEntry(clazz.replace(".", "/"));
		
		String def = original[original.length-1];

		MethodDescriptor descriptor = new MethodDescriptor("("+def.replace("(", "€").split("€")[1]);

		MethodEntry obfuscatedEntry = new MethodEntry(ownerClass, def.replace("(", "€").split("€")[0], descriptor);
int variableIndex = Integer.parseInt(tokens[4]);

		String mapping = tokens[2];
		LocalVariableEntry obfuscatedvar = new LocalVariableEntry(obfuscatedEntry, variableIndex, "", true, null);
		return new MappingPair<>(obfuscatedvar, new EntryMapping(mapping));
	}

	
}
