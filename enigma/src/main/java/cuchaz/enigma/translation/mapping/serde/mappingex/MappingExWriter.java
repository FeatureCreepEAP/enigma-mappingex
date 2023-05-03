package cuchaz.enigma.translation.mapping.serde.mappingex;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import org.tinylog.Logger;

import com.google.common.collect.Lists;

import cuchaz.enigma.ProgressListener;
import cuchaz.enigma.translation.mapping.EntryMapping;
import cuchaz.enigma.translation.mapping.MappingDelta;
import cuchaz.enigma.translation.mapping.serde.LfPrintWriter;
import cuchaz.enigma.translation.mapping.serde.MappingSaveParameters;
import cuchaz.enigma.translation.mapping.serde.MappingsWriter;
import cuchaz.enigma.translation.mapping.tree.EntryTree;
import cuchaz.enigma.translation.mapping.tree.EntryTreeNode;
import cuchaz.enigma.translation.representation.entry.ClassEntry;
import cuchaz.enigma.translation.representation.entry.Entry;
import cuchaz.enigma.translation.representation.entry.FieldEntry;
import cuchaz.enigma.translation.representation.entry.LocalVariableEntry;
import cuchaz.enigma.translation.representation.entry.MethodEntry;

public class MappingExWriter implements MappingsWriter{
public static MappingExWriter INSTANCE = new MappingExWriter();

@Override
public void write(EntryTree<EntryMapping> mappings, MappingDelta<EntryMapping> delta, Path path,
		ProgressListener progress, MappingSaveParameters saveParameters) {
	// TODO Auto-generated method stub
	int complete = 0;
	//Odd format of try
	try (PrintWriter writer = new LfPrintWriter(Files.newBufferedWriter(path))) {
		writer.println("tipo¶original¶nuevo¶def¶pos¶desc");
	ArrayList<EntryTreeNode<EntryMapping>> entry_list =	Lists.newArrayList(mappings);		
		progress.init(entry_list.size(), "Exporting");
	for (int i = 0; i < entry_list.size(); i++) {
	Entry<?> entry = entry_list.get(i).getEntry();
	EntryMapping map = entry_list.get(i).getValue();
	if (entry instanceof ClassEntry) {
		ClassEntry class_entry = (ClassEntry)entry;
	if (map != null) {
	String desc;
		if (map.javadoc()!=null) {desc = map.javadoc();}else {desc="";}
		writer.println("Class¶"+class_entry.getFullName().replace("/", ".")+"¶"+map.targetName().replace("/", ".")+"¶nil¶nil¶"+desc);	
	}
	}else if(entry instanceof FieldEntry) {
		FieldEntry field_entry = (FieldEntry)entry;
		if (map != null) {
			String desc;
				if (map.javadoc()!=null) {desc = map.javadoc();}else {desc="";}
				writer.println("Var¶"+field_entry.getFullName().replace("/", ".")+":"+field_entry.getDesc().toString()+"¶"+map.targetName().replace("/", ".")+"¶nil¶nil¶"+desc);	
			}
		
	}else if(entry instanceof MethodEntry) {
		MethodEntry method_entry = (MethodEntry)entry;
		if (map != null) {
			String desc;
				if (map.javadoc()!=null) {desc = map.javadoc();}else {desc="";}
				writer.println("Def¶"+method_entry.getFullName().replace("/", ".")+method_entry.getDesc().toString()+"¶"+map.targetName().replace("/", ".")+"¶nil¶nil¶"+desc);	
			}
		
	}else if(entry instanceof LocalVariableEntry) {
		LocalVariableEntry local_entry = (LocalVariableEntry)entry;
		if (map != null) {
			String desc;
				if (map.javadoc()!=null) {desc = map.javadoc();}else {desc="";}
				writer.println("Param¶nil¶"+map.targetName().replace("/", ".")+"¶"+local_entry.getParent().getFullName().replace("/", ".")+local_entry.getParent().getDesc().toString()+"¶"+local_entry.getIndex()+"¶"+desc);	//We will handle specific names later possibly
			}
	}
		complete++;
	progress.step(complete, entry.getFullName());
	
	}
	
	}catch (IOException e) {
		Logger.error(e, "Failed to write to file {}", path);
	}
		
	
}
	



}
