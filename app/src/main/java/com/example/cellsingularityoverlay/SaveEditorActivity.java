package com.example.cellsingularityoverlay;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Offline save-file editor. It never opens another app's private directory:
 * users explicitly import a save they are allowed to access and export a new copy.
 */
public class SaveEditorActivity extends Activity {
    private static final int OPEN_SAVE = 41, CREATE_SAVE = 42;
    private byte[] source, working;
    private String sourceName = "save";
    private final List<Entry> entries = new ArrayList<>();
    private LinearLayout list;
    private EditText filter;

    static final class Entry {
        String key, value, section;
        int start, end;
        Entry(String k, String v, String s, int a, int b) {
            key=k; value=v; section=s; start=a; end=b;
        }
    }
    static final class Record {
        int end, id, lengthPos;
        String text;
        Record(int e,int i,int p,String t){end=e;id=i;lengthPos=p;text=t;}
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24,24,24,24);
        root.setBackgroundColor(0xFF10151F);
        TextView title=new TextView(this);
        title.setText("CTS  /  存档编辑器");
        title.setTextColor(0xFF70E7FF); title.setTextSize(22);
        root.addView(title);
        TextView note=new TextView(this);
        note.setText("导入你手动导出的存档，编辑后另存为新文件。原文件不会被覆盖；本工具无法直接读取游戏私有目录。");
        note.setTextColor(0xFFE2E8F0); note.setPadding(0,12,0,12);
        root.addView(note);
        Button open=new Button(this); open.setText("导入存档文件");
        open.setOnClickListener(v->{
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("*/*");
            startActivityForResult(i,OPEN_SAVE);
        }); root.addView(open);
        Button export=new Button(this); export.setText("导出修改后的副本");
        export.setOnClickListener(v->{
            if(working==null){toast("请先导入存档");return;}
            Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE); i.setType("application/octet-stream");
            i.putExtra(Intent.EXTRA_TITLE,sourceName+"-edited.gd");
            startActivityForResult(i,CREATE_SAVE);
        }); root.addView(export);
        filter=new EditText(this); filter.setSingleLine(true);
        filter.setHint("筛选变量名称（如 entropy / ideas / gene）");
        filter.addTextChangedListener(new android.text.TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){render();}
            public void afterTextChanged(android.text.Editable e){}
        }); root.addView(filter);
        ScrollView scroll=new ScrollView(this);
        list=new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
    }

    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}

    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(result!=RESULT_OK||data==null)return;
        try{
            if(request==OPEN_SAVE){
                Uri uri=data.getData();
                try(InputStream in=getContentResolver().openInputStream(uri); ByteArrayOutputStream out=new ByteArrayOutputStream()){
                    byte[] buf=new byte[8192]; int n; while((n=in.read(buf))>0)out.write(buf,0,n);
                    source=out.toByteArray(); working=source.clone();
                }
                String name=uri.getLastPathSegment(); if(name!=null)sourceName=name.replaceAll("[^a-zA-Z0-9._-]","_");
                parse(); render();
                toast("已导入 "+entries.size()+" 个可识别变量；原文件未修改");
            }else if(request==CREATE_SAVE){
                try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"w")){
                    if(out==null)throw new IOException("无法创建输出文件");
                    out.write(working); out.flush();
                }
                toast("已导出副本。是否能被游戏接受取决于存档格式及游戏版本。");
            }
        }catch(Exception e){toast("操作失败："+e.getMessage());}
    }

    private static long u32(byte[] b,int p){
        return ((long)b[p]&255)|(((long)b[p+1]&255)<<8)|(((long)b[p+2]&255)<<16)|(((long)b[p+3]&255)<<24);
    }
    private static long i64(byte[] b,int p){return ByteBuffer.wrap(b,p,8).order(ByteOrder.LITTLE_ENDIAN).getLong();}
    private static double f64(byte[] b,int p){return ByteBuffer.wrap(b,p,8).order(ByteOrder.LITTLE_ENDIAN).getDouble();}
    private static int[] varint(byte[] b,int p){
        long v=0; for(int n=0;n<5;n++){if(p+n>=b.length)return null;int x=b[p+n]&255;v|=(long)(x&127)<<(7*n);if((x&128)==0)return new int[]{(int)v,n+1};}
        return null;
    }
    private static byte[] encodeVarint(int v){
        ByteArrayOutputStream o=new ByteArrayOutputStream();
        while(v>=128){o.write((v&127)|128);v>>>=7;}o.write(v);return o.toByteArray();
    }
    private void parse(){
        entries.clear(); if(working==null)return;
        List<Record> records=new ArrayList<>(); int i=0;
        while(i+6<=working.length){
            if((working[i]&255)!=6){i++;continue;}
            long id=u32(working,i+1); int[] vl=varint(working,i+5);
            if(vl==null){i++;continue;} int start=i+5+vl[1], end=start+vl[0];
            if(end<start||end>working.length){i++;continue;}
            String text;
            try{text=new String(working,start,vl[0],StandardCharsets.UTF_8);
                if(!Arrays.equals(text.getBytes(StandardCharsets.UTF_8),Arrays.copyOfRange(working,start,end))){i++;continue;}
            }catch(Exception ex){i++;continue;}
            records.add(new Record(end,(int)id,i+5,text)); i=end;
        }
        Set<Long> referenced=new HashSet<>();
        for(Record r:records){int p=r.end;if(!r.text.isEmpty()&&p+5<=working.length&&(working[p]&255)==9)referenced.add(u32(working,p+1));}
        Map<Long,Integer> objects=new HashMap<>();
        for(i=0;i+25<=working.length;i++){
            if((working[i]&255)==1&&((working[i+5]&255)==0x25||(working[i+5]&255)==0x27))objects.putIfAbsent(u32(working,i+1),i);
        }
        for(i=0;i+25<=working.length;i++){
            if((working[i]&255)!=1)continue; long id=u32(working,i+1);
            if(!referenced.contains(id)||objects.containsKey(id))continue;
            double owned=f64(working,i+9); long exp=i64(working,i+17);
            if(Double.isFinite(owned)&&(owned==0?exp==0:Math.abs(owned)>=1e-6&&Math.abs(owned)<1e6&&Math.abs(exp)<=1000000))objects.put(id,i);
        }
        for(Record key:records){
            if(key.text.isEmpty())continue;
            for(Record value:records){
                if(value.lengthPos==key.end+5 && key.id+1==value.id){
                    entries.add(new Entry(key.text,value.text,"custom",value.lengthPos,value.end));break;
                }
            }
            int p=key.end;
            if(p+5<=working.length&&(working[p]&255)==9){
                Integer at=objects.get(u32(working,p+1));
                if(at!=null){
                    double owned=f64(working,at+9);long exp=i64(working,at+17);
                    entries.add(new Entry(key.text,displayNumber(owned,exp),"meta",at+9,at+25));
                }
            }
        }
    }
    private static String displayNumber(double n,long e){
        if(n==0)return "0"; if(!Double.isFinite(n)||Math.abs(e)>300)return n+"e"+e;
        double v=n*Math.pow(10,e); if(Double.isFinite(v)&&v!=0&&Math.abs(v)<1e16)return String.format(Locale.US,"%.12g",v);
        return n+"e"+e;
    }
    private void render(){
        if(list==null)return; list.removeAllViews();
        String q=filter==null?"":filter.getText().toString().toLowerCase(Locale.ROOT);
        for(int index=0;index<entries.size();index++){
            Entry e=entries.get(index); if(!e.key.toLowerCase(Locale.ROOT).contains(q))continue;
            TextView row=new TextView(this);
            row.setText(e.key+"\n"+e.value+"   ["+e.section+"]");
            row.setTextColor(0xFFE2E8F0);row.setTextSize(14);row.setPadding(12,14,12,14);
            row.setBackgroundColor(index%2==0?0xFF1B2736:0xFF121D2A);
            list.addView(row);
            row.setOnClickListener(v->editEntry(e));
        }
    }
    private void editEntry(Entry selected){
        EditText input=new EditText(this);input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        input.setText(selected.value);input.setSelectAllOnFocus(true);
        new AlertDialog.Builder(this).setTitle("编辑变量")
            .setMessage(selected.key+"\n保存时仅修改导出的副本。")
            .setView(input).setNegativeButton("取消",null)
            .setPositiveButton("应用",(d,w)->{
                try{
                    parse();
                    Entry current=null;
                    for(Entry e:entries)if(e.key.equals(selected.key)&&e.section.equals(selected.section)&&e.value.equals(selected.value)){current=e;break;}
                    if(current==null)throw new IllegalStateException("变量已变化，请重新选择");
                    byte[] replacement;
                    if(current.section.equals("custom")){
                        byte[] text=input.getText().toString().getBytes(StandardCharsets.UTF_8);
                        ByteArrayOutputStream out=new ByteArrayOutputStream();out.write(encodeVarint(text.length));out.write(text);replacement=out.toByteArray();
                    }else{
                        String raw=input.getText().toString().trim().toLowerCase(Locale.ROOT);
                        String[] parts=raw.split("e", -1);
                        if(parts.length>2)throw new IllegalArgumentException("数值格式错误");
                        double mant=Double.parseDouble(parts[0]);
                        if(!Double.isFinite(mant))throw new IllegalArgumentException("尾数必须是有限数值");
                        long exp=parts.length==2?Long.parseLong(parts[1]):0L;
                        if(Math.abs(exp)>1000000L)throw new IllegalArgumentException("指数超出安全范围");
                        if(mant==0){exp=0;}
                        else{
                            while(Math.abs(mant)>=10.0){mant/=10.0;exp=Math.addExact(exp,1L);}
                            while(Math.abs(mant)<1.0){mant*=10.0;exp=Math.subtractExact(exp,1L);}
                        }
                        ByteBuffer b=ByteBuffer.allocate(16).order(ByteOrder.LITTLE_ENDIAN);b.putDouble(mant);b.putLong(exp);replacement=b.array();
                    }
                    byte[] next=new byte[working.length-(current.end-current.start)+replacement.length];
                    System.arraycopy(working,0,next,0,current.start);
                    System.arraycopy(replacement,0,next,current.start,replacement.length);
                    System.arraycopy(working,current.end,next,current.start+replacement.length,working.length-current.end);
                    working=next;parse();render();toast("已修改内存副本；请导出保存");
                }catch(Exception ex){toast("无法修改："+ex.getMessage());}
            }).show();
    }
}
