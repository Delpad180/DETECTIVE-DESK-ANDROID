package com.delpad.greyhackmobile;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private final int bg=Color.rgb(7,13,10), panel=Color.rgb(15,25,19), green=Color.rgb(105,230,154), muted=Color.rgb(151,177,160), amber=Color.rgb(231,196,106);
    private LinearLayout root, body, terminalLog;
    private EditText command;
    private String page="TERMINAL", cwd="/home/player";
    private final LinkedHashMap<String,String> files=new LinkedHashMap<>();
    private final HashSet<String> dirs=new HashSet<>();
    private boolean connected=false, missionDone=false;
    private TextView status;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(bg); getWindow().setNavigationBarColor(bg);
        dirs.addAll(Arrays.asList("/","/home","/home/player","/etc","/var","/var/log"));
        files.put("/home/player/readme.txt","Bienvenido a Grey Hack Mobile.\nExplora el sistema virtual y completa las misiones.");
        files.put("/home/player/notes.txt","Objetivo: localiza el servidor de entrenamiento.");
        files.put("/etc/hostname","greyhack-mobile");
        files.put("/var/log/system.log","[OK] Sistema iniciado\n[OK] Red de entrenamiento disponible");
        shell();
        show("TERMINAL");
        print("GREY HACK MOBILE 0.3.0");
        print("Simulador independiente · escribe help");
    }

    private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private TextView label(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setTypeface(Typeface.MONOSPACE,bold?1:0);t.setPadding(dp(8),dp(6),dp(8),dp(6));return t;
    }
    private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    private void shell(){
        root=col();root.setBackgroundColor(bg);root.setPadding(dp(10),dp(8),dp(10),dp(8));
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);root.addView(header);
        LinearLayout brand=col();header.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        brand.addView(label("GREY HACK",21,green,true));brand.addView(label("MOBILE // BUILD 0.3.0",9,muted,false));
        status=label("● SISTEMA LOCAL",10,green,true);header.addView(status);
        HorizontalScrollView hsv=new HorizontalScrollView(this);hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout nav=new LinearLayout(this);hsv.addView(nav);
        for(String p:new String[]{"TERMINAL","DESKTOP","FILES","MISSIONS"}){
            Button b=new Button(this);b.setText(p);b.setTextSize(10);b.setTextColor(green);b.setAllCaps(false);
            b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel));
            b.setOnClickListener(v->show(p));nav.addView(b);
        }
        root.addView(hsv);body=col();LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,0,1);bp.topMargin=dp(8);root.addView(body,bp);
        setContentView(root);
    }
    private void show(String p){
        page=p;body.removeAllViews();
        if(p.equals("TERMINAL")) terminal();
        else if(p.equals("FILES")) fileManager();
        else if(p.equals("DESKTOP")) desktop();
        else missions();
    }
    private void terminal(){
        ScrollView scroll=new ScrollView(this);scroll.setBackground(shape(panel,8));terminalLog=col();terminalLog.setPadding(dp(8),dp(8),dp(8),dp(8));scroll.addView(terminalLog);
        body.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);
        command=new EditText(this);command.setSingleLine(true);command.setTextColor(green);command.setHintTextColor(muted);command.setHint("Escribe un comando");command.setTextSize(14);
        row.addView(command,new LinearLayout.LayoutParams(0,dp(54),1));
        Button run=new Button(this);run.setText("RUN");run.setOnClickListener(v->{String s=command.getText().toString();command.setText("");exec(s);((InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(command.getWindowToken(),0);});row.addView(run);
        body.addView(row);
    }
    private void print(String s){if(terminalLog!=null){terminalLog.addView(label(s,12,s.startsWith("$")?amber:green,false));}}
    private String norm(String p){
        if(p==null||p.isEmpty())return cwd;
        String all=p.startsWith("/")?p:cwd+"/"+p;ArrayList<String> st=new ArrayList<>();
        for(String x:all.split("/")){if(x.isEmpty()||x.equals("."))continue;if(x.equals("..")){if(!st.isEmpty())st.remove(st.size()-1);}else st.add(x);}
        return "/"+android.text.TextUtils.join("/",st);
    }
    private ArrayList<String> children(String dir){
        ArrayList<String> out=new ArrayList<>();String pre=dir.equals("/")?"/":dir+"/";
        HashSet<String> all=new HashSet<>(dirs);all.addAll(files.keySet());
        for(String path:all)if(path.startsWith(pre)&&!path.substring(pre.length()).contains("/")&&!path.equals(dir))out.add(path);
        Collections.sort(out);return out;
    }
    private void exec(String raw){
        String s=raw.trim();if(s.isEmpty())return;print("$ "+s);
        String[] a=s.split("\\s+",3);String cmd=a[0],arg=a.length>1?a[1]:"",extra=a.length>2?a[2]:"";
        switch(cmd){
            case "help": for(String h:new String[]{"pwd | ls [ruta] | cd [ruta]","cat <archivo> | mkdir <nombre> | touch <archivo>","write <archivo> <texto> | rm <ruta>","whoami | date | uname | scan | connect <host> | exit | clear"})print(h);break;
            case "clear":terminalLog.removeAllViews();break;
            case "pwd":print(cwd);break;
            case "whoami":print("player");break;
            case "date":print(new SimpleDateFormat("EEE dd MMM yyyy HH:mm:ss",Locale.getDefault()).format(new Date()));break;
            case "uname":print("GreyHackOS Mobile 0.3.0 (virtual-arm64)");break;
            case "ls":{String d=norm(arg);if(!dirs.contains(d)){print("No es un directorio: "+d);break;}ArrayList<String> c=children(d);if(c.isEmpty())print("(directorio vacío)");else for(String f:c)print(f.substring(f.lastIndexOf('/')+1)+(dirs.contains(f)?"/":""));break;}
            case "cd":{String d=norm(arg);if(dirs.contains(d))cwd=d;else print("Directorio no encontrado: "+d);break;}
            case "cat":{String f=files.get(norm(arg));print(f==null?"Archivo no encontrado":f);break;}
            case "mkdir":{String f=norm(arg);if(arg.isEmpty())print("Uso: mkdir <nombre>");else if(dirs.contains(f)||files.containsKey(f))print("Ya existe");else{dirs.add(f);print("Directorio creado: "+f);}break;}
            case "touch":{String f=norm(arg);if(arg.isEmpty())print("Uso: touch <archivo>");else if(dirs.contains(f)||files.containsKey(f))print("Ya existe");else{files.put(f,"");print("Archivo creado: "+f);}break;}
            case "write":{String f=norm(arg);if(files.containsKey(f)){files.put(f,extra);print("Guardado: "+f);}else print("No existe. Usa touch primero.");break;}
            case "rm":{String f=norm(arg);if(f.equals("/")||f.equals(cwd))print("Ruta protegida");else if(dirs.contains(f)&&!children(f).isEmpty())print("Directorio no vacío");else if(dirs.remove(f)||files.remove(f)!=null)print("Eliminado: "+f);else print("No existe");break;}
            case "scan":print("Red de entrenamiento (simulada):");print("10.0.0.1  gateway      ACTIVO");print("10.0.0.24 lab-server   ACTIVO");print("10.0.0.42 archive      ACTIVO");break;
            case "connect":if(arg.equals("10.0.0.24")||arg.equals("lab-server")){connected=true;status.setText("● SESIÓN LAB");status.setTextColor(amber);print("Sesión simulada abierta con lab-server.");}else print("Host desconocido. Prueba connect 10.0.0.24");break;
            case "exit":connected=false;status.setText("● SISTEMA LOCAL");status.setTextColor(green);print("Sesión cerrada.");break;
            default:print("Comando desconocido. Escribe help.");
        }
    }
    private void desktop(){
        body.addView(label("ESCRITORIO DEL SISTEMA",16,green,true));
        for(String x:new String[]{"EXPLORADOR DE ARCHIVOS","TERMINAL","CENTRO DE MISIONES","RED DE ENTRENAMIENTO"}){
            Button b=new Button(this);b.setText("▣  "+x);b.setTextColor(green);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel));b.setOnClickListener(v->show(x.contains("ARCHIVOS")?"FILES":x.contains("MISIONES")?"MISSIONS":"TERMINAL"));body.addView(b);
        }
    }
    private void fileManager(){
        body.addView(label("EXPLORADOR  /  "+cwd,14,green,true));
        LinearLayout tools=new LinearLayout(this);Button up=new Button(this);up.setText("← ARRIBA");up.setOnClickListener(v->{cwd=norm("..");show("FILES");});tools.addView(up);
        Button home=new Button(this);home.setText("HOME");home.setOnClickListener(v->{cwd="/home/player";show("FILES");});tools.addView(home);body.addView(tools);
        ScrollView sc=new ScrollView(this);LinearLayout list=col();sc.addView(list);body.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        for(String f:children(cwd)){Button b=new Button(this);boolean dir=dirs.contains(f);b.setText((dir?"▰  ":"▤  ")+f.substring(f.lastIndexOf('/')+1));b.setTextColor(green);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel));b.setOnClickListener(v->{if(dir){cwd=f;show("FILES");}else editFile(f);});list.addView(b);}
    }
    private void editFile(String path){
        body.removeAllViews();body.addView(label("EDITOR  /  "+path,12,amber,true));
        EditText edit=new EditText(this);edit.setGravity(Gravity.TOP);edit.setTextColor(green);edit.setText(files.get(path));body.addView(edit,new LinearLayout.LayoutParams(-1,0,1));
        Button save=new Button(this);save.setText("GUARDAR");save.setOnClickListener(v->{files.put(path,edit.getText().toString());show("FILES");});body.addView(save);
    }
    private void missions(){
        body.addView(label("CENTRO DE OPERACIONES",16,green,true));
        body.addView(label("MISIÓN 01 / PRIMER CONTACTO",14,amber,true));
        body.addView(label("1. En TERMINAL ejecuta: scan\n2. Ejecuta: connect 10.0.0.24\n3. Comprueba el objetivo.",13,muted,false));
        Button check=new Button(this);check.setText("COMPROBAR OBJETIVO");check.setOnClickListener(v->{missionDone=connected;new AlertDialog.Builder(this).setMessage(missionDone?"MISIÓN COMPLETADA. Acceso al siguiente entrenamiento.":"Todavía no has conectado con el servidor simulado.").setPositiveButton("OK",null).show();});body.addView(check);
        body.addView(label("Todos los hosts y conexiones son ficticios. No hay acceso a redes reales.",10,muted,false));
    }
}
