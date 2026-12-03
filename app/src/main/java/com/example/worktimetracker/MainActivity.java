package com.example.worktimetracker;

import android.app.*;
import android.os.Bundle;
import android.os.Handler;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;


import android.os.Handler;
import android.graphics.drawable.GradientDrawable;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.*;
import android.database.sqlite.*;
import android.graphics.Color;
import android.view.*;
import android.widget.*;
import java.text.*;
import java.util.*;
import java.io.*;

public class MainActivity extends Activity {
    DB db; LinearLayout root, body, nav; TextView clock, status; Handler handler=new Handler();
    long selectedDay=dayStart(System.currentTimeMillis()); Calendar month=Calendar.getInstance();
    final int BG=Color.rgb(16,19,26), CARD=Color.rgb(29,35,46), FG=Color.rgb(238,242,248), MUTED=Color.rgb(155,166,183), GREEN=Color.rgb(68,196,133), RED=Color.rgb(231,94,94), BLUE=Color.rgb(92,151,240);
    String page="Home";
    static long dayStart(long t){ Calendar c=Calendar.getInstance(); c.setTimeInMillis(t); c.set(Calendar.HOUR_OF_DAY,0);c.set(Calendar.MINUTE,0);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);return c.getTimeInMillis(); }
    static String date(long t){return new SimpleDateFormat("EEE, dd MMM yyyy",Locale.getDefault()).format(new Date(t));}
    static String time(long t){return new SimpleDateFormat("HH:mm",Locale.getDefault()).format(new Date(t));}
    static String dur(long ms){long m=Math.max(0,ms)/60000;return String.format(Locale.getDefault(),"%02d:%02d",m/60,m%60);}
    public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);db=new DB(this); draw(); handler.post(ticker);}
    Runnable ticker= new Runnable(){public void run(){if(clock!=null){clock.setText(new SimpleDateFormat("HH:mm:ss",Locale.getDefault()).format(new Date())); if(page.equals("Home")) refreshHome();} handler.postDelayed(this,1000);}};
    TextView text(String s,int size,int color){TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);return v;}
    GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);return d;}
    Button button(String s,int color,Runnable r){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setTextSize(15);b.setAllCaps(false);b.setBackground(bg(color,24));b.setOnClickListener(v->r.run());return b;}
    void draw(){root=new LinearLayout(this);root.setOrientation(1);root.setPadding(18,18,18,8);root.setBackgroundColor(BG);setContentView(root);
        TextView title=text("WORK TIME TRACKER",14,GREEN);title.setLetterSpacing(.12f);root.addView(title);
        TextView subtitle=text(page,27,FG);subtitle.setPadding(0,6,0,14);root.addView(subtitle);
        ScrollView scroll=new ScrollView(this);body=new LinearLayout(this);body.setOrientation(1);body.setPadding(0,0,0,12);scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=new LinearLayout(this);nav.setOrientation(0);String[] tabs={"Home","Calendar","Stats","History"};for(String t:tabs){Button b=new Button(this);b.setText(t);b.setTextSize(12);b.setTextColor(t.equals(page)?GREEN:FG);b.setAllCaps(false);b.setBackgroundColor(BG);b.setOnClickListener(v->{page=t;draw();});nav.addView(b,new LinearLayout.LayoutParams(0,54,1));}root.addView(nav);
        if(page.equals("Home"))home();else if(page.equals("Calendar"))calendarPage();else if(page.equals("Stats"))stats();else history();
    }
    void card(String title,String value){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(16,14,16,14);c.setBackground(bg(CARD,20));TextView a=text(title,13,MUTED),b=text(value,24,FG);c.addView(a);c.addView(b);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=10;body.addView(c,p);}
    void home(){clock=text("",42,FG);body.addView(clock);body.addView(text(date(System.currentTimeMillis()),15,MUTED));status=text("",16,GREEN);status.setPadding(0,16,0,12);body.addView(status);
        LinearLayout row=new LinearLayout(this);Button start=button("▶  START WORK",GREEN,()->startWork());Button end=button("■  END WORK",RED,()->endWork());row.addView(start,new LinearLayout.LayoutParams(0,64,1));LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(0,64,1);ep.leftMargin=8;row.addView(end,ep);body.addView(row);
        card("WORKED TODAY",dur(db.total(dayStart(System.currentTimeMillis()),dayStart(System.currentTimeMillis())+86400000L)));
        card("SESSIONS TODAY",String.valueOf(db.count(dayStart(System.currentTimeMillis()),dayStart(System.currentTimeMillis())+86400000L)));
        card("ACTIVE SESSION",db.active()==null?"—":dur(System.currentTimeMillis()-db.active().start));
        TextView add=text("+ Add a missed session",16,BLUE);add.setPadding(4,18,4,18);add.setOnClickListener(v->editDialog(null));body.addView(add);refreshHome();
    }
    void refreshHome(){if(status==null)return;Session a=db.active();status.setText(a==null?"●  NOT WORKING":"●  CURRENTLY WORKING");status.setTextColor(a==null?MUTED:GREEN);}
    void startWork(){if(db.active()!=null){toast("A session is already active.");return;}db.add(System.currentTimeMillis(),0);draw();}
    void endWork(){Session a=db.active();if(a==null){toast("There is no active session.");return;}db.finish(a.id,System.currentTimeMillis());draw();}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
    void calendarPage(){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER);Button prev=button("‹",CARD,()->{month.add(Calendar.MONTH,-1);draw();});Button next=button("›",CARD,()->{month.add(Calendar.MONTH,1);draw();});TextView m=text(new SimpleDateFormat("MMMM yyyy",Locale.getDefault()).format(month.getTime()),19,FG);r.addView(prev);r.addView(m,new LinearLayout.LayoutParams(0,50,1));r.addView(next);body.addView(r);
        Calendar c=(Calendar)month.clone();c.set(Calendar.DAY_OF_MONTH,1);int offset=(c.get(Calendar.DAY_OF_WEEK)+5)%7;String[] days={"M","T","W","T","F","S","S"};GridLayout grid=new GridLayout(this);grid.setColumnCount(7);for(String d:days){TextView x=text(d,13,MUTED);x.setGravity(Gravity.CENTER);grid.addView(x,new GridLayout.LayoutParams());}
        for(int i=0;i<offset;i++)grid.addView(text("",14,FG),new GridLayout.LayoutParams());
        int max=c.getActualMaximum(Calendar.DAY_OF_MONTH);for(int d=1;d<=max;d++){final int day=d;Calendar dc=(Calendar)c.clone();dc.set(Calendar.DAY_OF_MONTH,d);long ds=dayStart(dc.getTimeInMillis());boolean worked=db.count(ds,ds+86400000L)>0;TextView x=text((worked?"•\n":"\n")+d,15,worked?GREEN:FG);x.setGravity(Gravity.CENTER);x.setPadding(2,7,2,7);x.setBackground(ds==selectedDay?bg(CARD,12):bg(BG,12));x.setOnClickListener(v->{selectedDay=ds;draw();});GridLayout.LayoutParams lp=new GridLayout.LayoutParams();lp.width=0;lp.columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f);grid.addView(x,lp);}body.addView(grid);
        body.addView(text(date(selectedDay)+"  •  "+dur(db.total(selectedDay,selectedDay+86400000L)),17,GREEN));listSessions(selectedDay,selectedDay+86400000L);
        body.addView(button("+ Add session",BLUE,()->editDialog(new Session(0,selectedDay+9*3600000L,selectedDay+10*3600000L))));
    }
    void stats(){Calendar now=Calendar.getInstance(),m=(Calendar)now.clone();m.set(Calendar.DAY_OF_MONTH,1);long from=dayStart(m.getTimeInMillis());m.add(Calendar.MONTH,1);long to=dayStart(m.getTimeInMillis());long total=db.total(from,to);int days=db.workDays(from,to),count=db.count(from,to);card("THIS MONTH",dur(total));card("DAYS WORKED",String.valueOf(days));card("TOTAL SESSIONS",String.valueOf(count));card("AVERAGE PER WORKDAY",days==0?"00:00":dur(total/days));body.addView(text("Daily breakdown",19,FG));for(long d=from;d<to;d+=86400000L){int n=db.count(d,d+86400000L);if(n>0)body.addView(text(date(d)+"   "+dur(db.total(d,d+86400000L))+"   • "+n+" sessions",14,MUTED));}}
    void history(){body.addView(button("Export CSV",BLUE,()->exportCsv()));body.addView(button("Backup JSON",CARD,()->backup()));body.addView(button("Restore JSON backup",CARD,()->restore()));Cursor c=db.all();while(c.moveToNext()){Session s=new Session(c.getLong(0),c.getLong(1),c.getLong(2));sessionRow(s);}c.close();}
    void listSessions(long from,long to){Cursor c=db.range(from,to);while(c.moveToNext())sessionRow(new Session(c.getLong(0),c.getLong(1),c.getLong(2)));c.close();}
    void sessionRow(Session s){LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(14,12,14,12);box.setBackground(bg(CARD,16));TextView t=text(date(s.start)+"   "+time(s.start)+" – "+(s.end==0?"ACTIVE":time(s.end)),15,FG);box.addView(t);box.addView(text(s.end==0?"In progress":dur(s.end-s.start),14,GREEN));LinearLayout actions=new LinearLayout(this);Button e=button("Edit",BLUE,()->editDialog(s));Button d=button("Delete",RED,()->new AlertDialog.Builder(this).setMessage("Delete this session?").setNegativeButton("Cancel",null).setPositiveButton("Delete",(a,b)->{db.delete(s.id);draw();}).show());actions.addView(e);actions.addView(d);box.addView(actions);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=8;body.addView(box,p);}
    void editDialog(Session s){boolean add=s==null||s.id==0;long st=s==null?System.currentTimeMillis():s.start,en=s==null?0:s.end;LinearLayout l=new LinearLayout(this);l.setPadding(20,8,20,8);l.setOrientation(1);EditText start=new EditText(this),end=new EditText(this);start.setSingleLine();end.setSingleLine();start.setHint("Start: yyyy-MM-dd HH:mm");end.setHint("End: yyyy-MM-dd HH:mm (blank = active)");SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US);start.setText(f.format(new Date(st)));if(en>0)end.setText(f.format(new Date(en)));l.addView(start);l.addView(end);
        new AlertDialog.Builder(this).setTitle(add?"Add session":"Edit session").setView(l).setNegativeButton("Cancel",null).setPositiveButton("Save",(a,b)->{try{long x=f.parse(start.getText().toString()).getTime();String z=end.getText().toString().trim();long y=z.isEmpty()?0:f.parse(z).getTime();if(y>0&&y<x)throw new Exception();if(y==0&&db.active()!=null&&(s==null||db.active().id!=s.id))throw new Exception();if(s!=null&&s.id>0)db.update(s.id,x,y);else db.add(x,y);draw();}catch(Exception ex){toast("Invalid dates/times or another active session exists.");}}).show();}
    void exportCsv(){try{File file=new File(getExternalFilesDir(null),"work-history.csv");PrintWriter p=new PrintWriter(file);p.println("start,end,duration_minutes");Cursor c=db.all();SimpleDateFormat fmt=new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US);while(c.moveToNext()){long a=c.getLong(1),b=c.getLong(2);p.println(fmt.format(new Date(a))+","+(b==0?"":fmt.format(new Date(b)))+","+(b==0?"":(b-a)/60000));}c.close();p.close();share(file,"text/csv");}catch(Exception e){toast("Export failed");}}
    void backup(){try{File f=new File(getExternalFilesDir(null),"work-backup.json");PrintWriter p=new PrintWriter(f);p.print(db.json());p.close();share(f,"application/json");}catch(Exception e){toast("Backup failed");}}
    void restore(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,42);}
    protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==42&&res==RESULT_OK&&data!=null)try{InputStream in=getContentResolver().openInputStream(data.getData());ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=in.read(b))>0)o.write(b,0,n);db.restore(o.toString("UTF-8"));draw();toast("Backup restored (duplicate sessions skipped).");}catch(Exception e){toast("Restore failed: invalid backup.");}}
    void share(File f,String type){Intent i=new Intent(Intent.ACTION_SEND);i.setType(type);i.putExtra(Intent.EXTRA_STREAM,androidx.core.content.FileProvider.getUriForFile(this,"com.example.worktimetracker.fileprovider",f));i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);try{startActivity(Intent.createChooser(i,"Share file"));}catch(Exception e){toast("File saved in app storage.");}}
    static class Session{long id,start,end;Session(long i,long s,long e){id=i;start=s;end=e;}}
    class DB extends SQLiteOpenHelper{
        DB(Context c){super(c,"worktime.db",null,1);}public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE sessions(id INTEGER PRIMARY KEY AUTOINCREMENT,start INTEGER NOT NULL,end INTEGER NOT NULL DEFAULT 0)");}public void onUpgrade(SQLiteDatabase d,int a,int b){}
        void add(long s,long e){getWritableDatabase().execSQL("INSERT INTO sessions(start,end) VALUES(?,?)",new Object[]{s,e});}
        void finish(long id,long e){getWritableDatabase().execSQL("UPDATE sessions SET end=? WHERE id=?",new Object[]{e,id});}
        void update(long id,long s,long e){getWritableDatabase().execSQL("UPDATE sessions SET start=?,end=? WHERE id=?",new Object[]{s,e,id});}
        void delete(long id){getWritableDatabase().delete("sessions","id=?",new String[]{""+id});}
        Session active(){Cursor c=getReadableDatabase().rawQuery("SELECT id,start,end FROM sessions WHERE end=0 LIMIT 1",null);Session s=c.moveToFirst()?new Session(c.getLong(0),c.getLong(1),c.getLong(2)):null;c.close();return s;}
        Cursor all(){return getReadableDatabase().rawQuery("SELECT id,start,end FROM sessions ORDER BY start DESC",null);}
        Cursor range(long a,long b){return getReadableDatabase().rawQuery("SELECT id,start,end FROM sessions WHERE start>=? AND start<? ORDER BY start",new String[]{""+a,""+b});}
        int count(long a,long b){Cursor c=range(a,b);int n=c.getCount();c.close();return n;}
        long total(long a,long b){Cursor c=range(a,b);long t=0;while(c.moveToNext()){long e=c.getLong(2);t+=(e==0?System.currentTimeMillis():e)-c.getLong(1);}c.close();return t;}
        int workDays(long a,long b){Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(DISTINCT date(start/1000,'unixepoch','localtime')) FROM sessions WHERE start>=? AND start<?",new String[]{""+a,""+b});int n=c.moveToFirst()?c.getInt(0):0;c.close();return n;}
        String json(){StringBuilder s=new StringBuilder("{\"sessions\":[");Cursor c=all();boolean first=true;while(c.moveToNext()){if(!first)s.append(",");first=false;s.append("{\"start\":").append(c.getLong(1)).append(",\"end\":").append(c.getLong(2)).append("}");}c.close();return s.append("]}").toString();}
        void restore(String j)throws Exception{java.util.regex.Matcher m=java.util.regex.Pattern.compile("\\{\\\"start\\\":(\\d+),\\\"end\\\":(\\d+)\\}").matcher(j);while(m.find()){long s=Long.parseLong(m.group(1)),e=Long.parseLong(m.group(2));if(e>0&&e<s)continue;Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM sessions WHERE start=? AND end=?",new String[]{""+s,""+e});boolean exists=c.moveToFirst()&&c.getInt(0)>0;c.close();if(!exists)add(s,e);}}
    }
}
