package com.hexnfc.pixel;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.MifareUltralight;
import android.nfc.tech.NfcA;
import android.nfc.tech.Ndef;
import android.widget.*;
import android.graphics.Typeface;
import android.view.ViewGroup;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity implements NfcAdapter.ReaderCallback {
 private NfcAdapter adapter;
 private TextView output, status;
 private String report = "";
 private static String hex(byte[] data) {
  if (data == null) return "Unavailable";
  StringBuilder s = new StringBuilder();
  for (byte b : data) s.append(String.format(Locale.US,"%02X ",b & 255));
  return s.toString().trim();
 }
 @Override public void onCreate(Bundle state) {
  super.onCreate(state);
  LinearLayout root = new LinearLayout(this); root.setOrientation(1);
  root.setPadding(24,24,24,24);
  root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(24,24+i.getSystemWindowInsetTop(),24,24+i.getSystemWindowInsetBottom());return i;});
  TextView title = new TextView(this); title.setText("HexNFC / Pixel"); title.setTextSize(26); root.addView(title);
  status = new TextView(this); status.setText("Ready • Read-only"); root.addView(status);
  Button export = new Button(this); export.setText("Export scan"); root.addView(export);
  export.setOnClickListener(v->{if(report.isEmpty()) return; Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT); i.setType("text/plain"); i.addCategory(Intent.CATEGORY_OPENABLE); i.putExtra(Intent.EXTRA_TITLE,"nfc-scan.txt"); startActivityForResult(i,10);});
  ScrollView scroll = new ScrollView(this); output = new TextView(this); output.setTypeface(Typeface.MONOSPACE); output.setTextIsSelectable(true); output.setText("Hold an NFC tag near the back of your phone."); scroll.addView(output); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  setContentView(root); adapter=NfcAdapter.getDefaultAdapter(this);
 }
 @Override protected void onResume(){super.onResume(); if(adapter==null){status.setText("NFC hardware unavailable");return;} if(!adapter.isEnabled()){status.setText("Enable NFC in Android settings");return;} status.setText("Ready • Read-only"); adapter.enableReaderMode(this,this,NfcAdapter.FLAG_READER_NFC_A|NfcAdapter.FLAG_READER_NFC_B|NfcAdapter.FLAG_READER_NFC_F|NfcAdapter.FLAG_READER_NFC_V,null);}
 @Override protected void onPause(){if(adapter!=null) adapter.disableReaderMode(this);super.onPause();}
 @Override public void onTagDiscovered(Tag tag){
  StringBuilder s=new StringBuilder("UID: ").append(hex(tag.getId())).append("\n\nTechnologies:\n");
  for(String t:tag.getTechList())s.append(t).append('\n');
  NfcA a=NfcA.get(tag); if(a!=null)s.append("\nATQA: ").append(hex(a.getAtqa())).append("\nSAK: ").append(String.format(Locale.US,"%04X",a.getSak() & 65535)).append('\n');
  Ndef n=Ndef.get(tag); if(n!=null){s.append("\nNDEF type: ").append(n.getType()).append("\nCapacity: ").append(n.getMaxSize()).append(" bytes\n"); if(n.getCachedNdefMessage()!=null)s.append("NDEF bytes: ").append(hex(n.getCachedNdefMessage().toByteArray())).append('\n');}
  MifareUltralight m=MifareUltralight.get(tag);
  if(m!=null){s.append("\nUltralight type: ").append(m.getType()).append("\nPublic header pages (00–03):\n"); try {m.connect();byte[] b=m.readPages(0); for(int p=0;p<4;p++){s.append(String.format(Locale.US,"%02X: ",p));for(int j=0;j<4;j++)s.append(String.format(Locale.US,"%02X ",b[p*4+j]&255));s.append('\n');}}catch(Exception e){s.append("Read unavailable: ").append(e.getClass().getSimpleName());}finally{try{m.close();}catch(Exception ignored){}}}
  String result=s.toString();runOnUiThread(()->{report=result;output.setText(result);status.setText("Scan complete • No data written");});
 }
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==10&&result==RESULT_OK&&data!=null&&data.getData()!=null){try(java.io.OutputStream out=getContentResolver().openOutputStream(data.getData())){if(out==null)throw new java.io.IOException();out.write(report.getBytes(StandardCharsets.UTF_8));Toast.makeText(this,"Exported",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(this,"Export failed",Toast.LENGTH_LONG).show();}}}
}
