// Tao DOCX va PDF tu cung noi dung va phep do font. Khong tac dong Oracle.
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');
const ROOT = path.resolve(__dirname,'..');
const REPO = path.resolve(ROOT,'..');
function dependency(name) {
  try { return require(name); } catch (_) {
    return require(path.join(REPO,'target/report-build/pdf-tools/node_modules',name));
  }
}
const {PDFDocument,rgb,PDFName,PDFString} = dependency('pdf-lib');
const fontkit = dependency('@pdf-lib/fontkit');
const {report,oral} = require('./noi_dung.cjs');
const PW=595.276, PH=841.89, L=85.04, R=56.69, TOP=68, BOTTOM=64, WIDTH=PW-L-R;
const blue='#163F59', gray='#586875', pale='#F0F5F8', border='#C4D2DC';
const esc=s=>String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
const color=h=>rgb(...h.replace('#','').match(/../g).map(x=>parseInt(x,16)/255));
const twip=p=>Math.round(p*20);

function splitText(text,font,size,width) {
  const lines=[];
  for (const original of String(text).split('\n')) {
    if (!original) {lines.push('');continue;}
    let line='';
    const words=original.split(/\s+/);
    for (let word of words) {
      if (line && font.widthOfTextAtSize(line+' '+word,size)>width) {lines.push(line);line='';}
      while (font.widthOfTextAtSize(word,size)>width) {
        let n=1;
        while (n<word.length && font.widthOfTextAtSize(word.slice(0,n+1),size)<=width)n++;
        if (line) {lines.push(line);line='';}
        lines.push(word.slice(0,n)); word=word.slice(n);
      }
      if (word) line+=(line?' ':'')+word;
    }
    if(line)lines.push(line);
  }
  return lines;
}
function codeLines(text,font,size,width) {
  return text.split('\n').flatMap(line=>{
    if(font.widthOfTextAtSize(line,size)<=width)return [line];
    const out=[];
    let rest=line;
    while(rest){let n=1;while(n<rest.length&&font.widthOfTextAtSize(rest.slice(0,n+1),size)<=width)n++;out.push(rest.slice(0,n));rest=rest.slice(n);}
    return out;
  });
}

function makeLayout(data,fonts,scale=1) {
  const ops=[];let y=PH-TOP;
  function paragraph(text,size=13,options={}) {
    size*=scale;const leading=(options.leading||size/scale*1.34)*scale;
    const font=fonts[options.font||'normal'];
    const lines=splitText(text,font,size,options.width||WIDTH);
    const before=(options.before||0)*scale,after=(options.after??8)*scale;
    y-=before;
    ops.push({kind:'text',lines,size,leading,fontKey:options.font||'normal',y,align:options.align||'left',after,before,color:options.color||'#111111',link:options.link});
    y-=lines.length*leading+after;
  }
  function tbl(headers,rows,widths) {
    const fractions=widths||headers.map(()=>1/headers.length);
    const colWidths=fractions.map(v=>v*WIDTH); const size=11.2*scale, leading=14.6*scale, pad=6*scale;
    const rr=[headers,...rows].map((row,ri)=>{
      const cells=row.map((c,i)=>splitText(c,fonts[ri?'normal':'bold'],size,colWidths[i]-pad*2));
      return {cells,height:Math.max(...cells.map(c=>c.length))*leading+pad*2,head:ri===0};
    });
    const height=rr.reduce((a,r)=>a+r.height,0);
    ops.push({kind:'table',rows:rr,colWidths,size,leading,pad,y,height,after:9*scale});y-=height+9*scale;
  }
  if(data.chapter==='cover') {
    paragraph('TRƯỜNG ĐẠI HỌC GIAO THÔNG VẬN TẢI',13.8,{font:'bold',align:'center',after:5});
    paragraph('KHOA CÔNG NGHỆ THÔNG TIN',13.5,{font:'bold',align:'center',after:12});
    const logoSize=115*scale,logoAfter=14*scale;
    ops.push({kind:'image',path:'so_do/logo_utc.jpeg',y,width:logoSize,height:logoSize,after:logoAfter,alt:'Logo Trường Đại học Giao thông Vận tải'});
    y-=logoSize+logoAfter;
    paragraph('BÁO CÁO BÀI TẬP LỚN',22,{font:'bold',align:'center',after:8});
    paragraph('Môn học: ORACLE',15,{font:'bold',align:'center',after:20});
    paragraph('ĐỀ TÀI',13,{align:'center',font:'bold',after:6});
    paragraph('ỨNG DỤNG ORACLE TRONG HỆ THỐNG\nQUẢN LÝ NHÀ HÀNG HẢI SẢN',18,{font:'bold',align:'center',leading:24,after:20});
    paragraph('Giảng viên hướng dẫn: ........................................',13,{after:9});
    paragraph('Sinh viên thực hiện: NHÓM 21',13,{font:'bold',after:6});
    tbl(['Thành viên','Mã sinh viên'],[['Hoàng Việt Đức','5260046'],['Nguyễn Cao Hoàng','5260063'],['Đỗ Minh Chiến','5260020'],['Lý Tiến Đạt','5260038']],[.66,.34]);
    paragraph('Lớp: LTCQ1CNTT     |     Khóa: k30.1',13,{after:18});
    paragraph('Hà Nội, năm 2026',13,{align:'center',font:'italic',after:0});
    return {ops,bottom:y,scale};
  }
  if(data.chapter&&data.chapter!=='toc') paragraph(data.chapter,11,{font:'bold',color:gray,after:7});
  paragraph(data.title,data.chapter==='toc'?19:16,{font:'bold',leading:21,color:blue,after:14});
  if(data.chapter==='toc'){
    const entries=[['Lời mở đầu và phạm vi báo cáo',3],['Chương 1. Bài toán và mục tiêu ứng dụng Oracle',4],['Chương 2. Thiết kế cơ sở dữ liệu',5],['2.1–2.2. Sơ đồ, khóa và các quan hệ',5],['2.3–2.6. Từ điển dữ liệu',7],['2.7. Chuẩn hóa và toàn vẹn',11],['Chương 3. SQL và triển khai dữ liệu',12],['3.1–3.2. Schema, sinh mã và DDL/DML',12],['3.3–3.4. JOIN và truy vấn báo cáo',14],['Chương 4. Ứng dụng PL/SQL',16],['4.1. Procedure cập nhật tồn kho',16],['4.2. Tổng phiếu và trigger chi tiết',17],['4.3. View, function, package đề xuất',18],['Chương 5. Giao dịch và xử lý đồng thời',19],['Chương 6. User, role và privilege',21],['Chương 7. Tích hợp và kiểm chứng',23],['7.1. Kết nối Java – Oracle',23],['7.2–7.3. Kiểm tra schema và kịch bản kiểm thử',24],['Chương 8. Kết quả và bài học',26],['8.1. Kiến thức đã vận dụng',26],['8.2. Hạn chế, hướng phát triển và kết luận',27],['Tài liệu tham khảo và đối chiếu mã nguồn',28]];
    entries.push(['Phụ lục A. Định lượng món, xuất kho và thống kê',29],['A.1–A.2. Định lượng món và trừ nguyên liệu',29],['A.3. Thống kê bán hàng và nhập–xuất–tồn',31]);
    for(const [label,num] of entries){
      const sz=11.9*scale,lead=17*scale;
      ops.push({kind:'toc',text:label,page:num,y,size:sz,leading:lead,after:6*scale});y-=lead+6*scale;
    }
    return {ops,bottom:y,scale};
  }
  for(const block of data.blocks){
    if(block.kind==='p')paragraph(block.text);
    if(block.kind==='h')paragraph(block.text,13,{font:'bold',color:blue,before:4,after:6});
    if(block.kind==='note')paragraph(block.text,10.6,{font:'italic',color:gray,after:8});
    if(block.kind==='link')paragraph(block.text,9.2,{color:blue,link:block.text,leading:12,after:7});
    if(block.kind==='table')tbl(block.headers,block.rows,block.widths);
    if(block.kind==='code'){
      const size=9.05*scale,leading=12.15*scale,pad=8*scale;
      const lines=codeLines(block.text,fonts.mono,size,WIDTH-pad*2);
      const height=lines.length*leading+pad*2;
      ops.push({kind:'code',lines,size,leading,pad,y,height,after:10*scale});y-=height+10*scale;
    }
    if(block.kind==='image'){
      const b=fs.readFileSync(path.join(ROOT,block.path));const iw=b.readUInt32BE(16),ih=b.readUInt32BE(20);
      const width=Math.min(block.width||WIDTH,WIDTH),height=width*ih/iw;
      ops.push({kind:'image',path:block.path,y,width,height,after:8*scale});y-=height+8*scale;
      paragraph(block.caption,10.5,{font:'italic',color:gray,align:'center',after:8});
    }
  }
  return {ops,bottom:y,scale};
}
function textPDF(page,line,x,y,font,size,c){if(line)page.drawText(line,{x,y,size,font,color:color(c)});}
async function pdf(data,name){
  const doc=await PDFDocument.create();doc.registerFontkit(fontkit);
  const fontDir=process.env.NHHS_FONT_DIR||'C:/Windows/Fonts';
  const files={normal:'times.ttf',bold:'timesbd.ttf',italic:'timesi.ttf',mono:'consola.ttf'};
  const fonts={};for(const [k,f]of Object.entries(files))fonts[k]=await doc.embedFont(fs.readFileSync(path.join(fontDir,f)),{subset:true});
  const layouts=data.map(d=>{for(const s of [1,.98,.96,.94,.92]){const l=makeLayout(d,fonts,s);if(l.bottom>=BOTTOM)return l;}throw Error('Page overflow: '+d.title);});
  const pages=data.map(()=>doc.addPage([PW,PH]));
  const annotations=[];
  for(let i=0;i<data.length;i++){
    const pg=pages[i],layout=layouts[i];
    if(data[i].chapter==='cover'){
      for(const inset of [49,52])pg.drawRectangle({x:inset,y:inset-10,width:PW-2*inset,height:PH-2*(inset-10),borderWidth:inset===49?1.3:.5,borderColor:color('#111111')});
    }
    else {
      textPDF(pg,'ORACLE  |  QUẢN LÝ NHÀ HÀNG HẢI SẢN',L,PH-36,fonts.normal,8.3,gray);
      pg.drawLine({start:{x:L,y:PH-43},end:{x:PW-R,y:PH-43},thickness:.5,color:color(border)});
      textPDF(pg,'Nhóm 21',L,37,fonts.normal,9,gray);
      const num=String(i+1);textPDF(pg,num,PW-R-fonts.normal.widthOfTextAtSize(num,9),37,fonts.normal,9,gray);
    }
    for(const op of layout.ops){
      if(op.kind==='text'){
        const f=fonts[op.fontKey];op.lines.forEach((line,k)=>{const x=op.align==='center'?L+(WIDTH-f.widthOfTextAtSize(line,op.size))/2:L;textPDF(pg,line,x,op.y-op.size-k*op.leading,f,op.size,op.color);});
        if(op.link)annotations.push({i,rect:[L,op.y-op.lines.length*op.leading,L+WIDTH,op.y],url:op.link});
      }
      if(op.kind==='code'){
        pg.drawRectangle({x:L,y:op.y-op.height,width:WIDTH,height:op.height,color:color('#F3F5F7')});
        op.lines.forEach((line,k)=>textPDF(pg,line,L+op.pad,op.y-op.pad-op.size-k*op.leading,fonts.mono,op.size,'#172B39'));
      }
      if(op.kind==='table'){
        let yy=op.y;
        for(let ri=0;ri<op.rows.length;ri++){
          const row=op.rows[ri];let xx=L;
          row.cells.forEach((lines,ci)=>{
            pg.drawRectangle({x:xx,y:yy-row.height,width:op.colWidths[ci],height:row.height,color:color(row.head?blue:ri%2===0?pale:'#FFFFFF'),borderColor:color(border),borderWidth:.4});
            lines.forEach((line,k)=>textPDF(pg,line,xx+op.pad,yy-op.pad-op.size-k*op.leading,row.head?fonts.bold:fonts.normal,op.size,row.head?'#FFFFFF':'#111111'));
            xx+=op.colWidths[ci];
          });yy-=row.height;
        }
      }
      if(op.kind==='image'){const bytes=fs.readFileSync(path.join(ROOT,op.path));const img=/\.jpe?g$/i.test(op.path)?await doc.embedJpg(bytes):await doc.embedPng(bytes);pg.drawImage(img,{x:L+(WIDTH-op.width)/2,y:op.y-op.height,width:op.width,height:op.height});}
      if(op.kind==='toc'){
        textPDF(pg,op.text,L,op.y-op.size,fonts.normal,op.size,'#111111');
        const num=String(op.page);textPDF(pg,num,PW-R-fonts.normal.widthOfTextAtSize(num,op.size),op.y-op.size,fonts.normal,op.size,blue);
        annotations.push({i,rect:[L,op.y-op.leading,PW-R,op.y+2],target:op.page-1});
      }
    }
  }
  for(const a of annotations){
    const annot=doc.context.obj({Type:'Annot',Subtype:'Link',Rect:a.rect,Border:[0,0,0],...(a.url?{A:{Type:'Action',S:'URI',URI:PDFString.of(a.url)}}:{Dest:[pages[a.target].ref,PDFName.of('Fit')]})});
    pages[a.i].node.addAnnot(doc.context.register(annot));
  }
  doc.setTitle(name.includes('Thuyet')?'Thuyết trình Oracle – Nhóm 21':'Báo cáo Oracle – Quản lý nhà hàng hải sản');doc.setAuthor('Nhóm 21');doc.setSubject('SQL, PL/SQL, giao dịch, phân quyền và tích hợp Oracle');
  fs.writeFileSync(path.join(ROOT,name+'.pdf'),await doc.save());
  return layouts;
}

function zip(files){
  const crcTable=Array.from({length:256},(_,i)=>{let c=i;for(let j=0;j<8;j++)c=(c&1)?0xEDB88320^(c>>>1):(c>>>1);return c>>>0;});
  function crc32(b){let c=0xFFFFFFFF;for(const x of b)c=crcTable[(c^x)&255]^(c>>>8);return(c^0xFFFFFFFF)>>>0;}
  let offset=0;const locals=[],central=[];
  for(const [name,content]of Object.entries(files)){
    const n=Buffer.from(name),data=Buffer.isBuffer(content)?content:Buffer.from(content),packed=zlib.deflateRawSync(data),crc=crc32(data);
    const l=Buffer.alloc(30);l.writeUInt32LE(0x04034b50);l.writeUInt16LE(20,4);l.writeUInt16LE(0x800,6);l.writeUInt16LE(8,8);l.writeUInt32LE(crc,14);l.writeUInt32LE(packed.length,18);l.writeUInt32LE(data.length,22);l.writeUInt16LE(n.length,26);locals.push(l,n,packed);
    const c=Buffer.alloc(46);c.writeUInt32LE(0x02014b50);c.writeUInt16LE(20,4);c.writeUInt16LE(20,6);c.writeUInt16LE(0x800,8);c.writeUInt16LE(8,10);c.writeUInt32LE(crc,16);c.writeUInt32LE(packed.length,20);c.writeUInt32LE(data.length,24);c.writeUInt16LE(n.length,28);c.writeUInt32LE(offset,42);central.push(c,n);offset+=l.length+n.length+packed.length;
  }
  const cd=Buffer.concat(central),end=Buffer.alloc(22);end.writeUInt32LE(0x06054b50);end.writeUInt16LE(central.length/2,8);end.writeUInt16LE(central.length/2,10);end.writeUInt32LE(cd.length,12);end.writeUInt32LE(offset,16);return Buffer.concat([...locals,cd,end]);
}
function docx(data,layouts,name){
  const W='http://schemas.openxmlformats.org/wordprocessingml/2006/main',RNS='http://schemas.openxmlformats.org/officeDocument/2006/relationships';
  const rels=[['rStyles','styles','styles.xml'],['rHeader','header','header1.xml'],['rFooter','footer','footer1.xml']];
  const media={};let n=0;
  function runs(lines,font,size,col,bold=false,italic=false){return lines.map((line,i)=>`${i?'<w:r><w:br/></w:r>':''}<w:r><w:rPr><w:rFonts w:ascii="${font}" w:hAnsi="${font}" w:eastAsia="${font}" w:cs="${font}"/><w:sz w:val="${Math.round(size*2)}"/><w:szCs w:val="${Math.round(size*2)}"/><w:color w:val="${col.replace('#','')}"/>${bold?'<w:b/>':''}${italic?'<w:i/>':''}<w:lang w:val="vi-VN"/></w:rPr><w:t xml:space="preserve">${esc(line)}</w:t></w:r>`).join('');}
  function para(lines,size,leading,options={}){
    const contents=runs(lines,options.font||'Times New Roman',size,options.color||'#111111',options.bold,options.italic);
    return `<w:p><w:pPr>${options.style?`<w:pStyle w:val="${options.style}"/>`:''}${options.pageBreak?'<w:pageBreakBefore/>':''}<w:spacing w:before="${twip(options.before||0)}" w:after="${twip(options.after||0)}" w:line="${twip(leading)}" w:lineRule="exact"/><w:ind w:firstLine="0"/><w:jc w:val="${options.align||'left'}"/>${options.shade?'<w:shd w:fill="F3F5F7"/>':''}</w:pPr>${options.bookmark?`<w:bookmarkStart w:id="${options.bookmark}" w:name="page_${options.bookmark}"/>`:''}${options.link?`<w:hyperlink r:id="${options.link}">${contents}</w:hyperlink>`:options.anchor?`<w:hyperlink w:anchor="page_${options.anchor}">${contents}</w:hyperlink>`:contents}${options.bookmark?`<w:bookmarkEnd w:id="${options.bookmark}"/>`:''}</w:p>`;
  }
  let body='';
  for(let i=0;i<data.length;i++){
    let first=true;
    for(const op of layouts[i].ops){
      if(op.kind==='text'){
        let rid;if(op.link){rid='rUrl'+(++n);rels.push([rid,'hyperlink',op.link,'External']);}
        const title=op.lines.join(' ').includes(data[i].title)&&data[i].chapter!=='cover';
        body+=para(op.lines,op.size,op.leading,{color:op.color,font:op.fontKey==='mono'?'Consolas':'Times New Roman',bold:op.fontKey==='bold',italic:op.fontKey==='italic',align:op.align,before:op.before,after:op.after,link:rid,pageBreak:i>0&&first,bookmark:first?i+1:undefined,style:title?'Heading1':undefined});
      }
      if(op.kind==='toc'){
        body+=`<w:p><w:pPr><w:tabs><w:tab w:val="right" w:leader="dot" w:pos="${twip(WIDTH)}"/></w:tabs><w:spacing w:after="${twip(op.after)}" w:line="${twip(op.leading)}" w:lineRule="exact"/></w:pPr><w:hyperlink w:anchor="page_${op.page}">${runs([op.text],'Times New Roman',op.size,'#111111')}<w:r><w:tab/></w:r>${runs([String(op.page)],'Times New Roman',op.size,blue)}</w:hyperlink></w:p>`;
      }
      if(op.kind==='code')body+=para(op.lines,op.size,op.leading,{font:'Consolas',color:'#172B39',shade:true,before:op.pad,after:op.pad+op.after});
      if(op.kind==='table'){
        body+=`<w:tbl><w:tblPr><w:tblW w:w="${twip(WIDTH)}" w:type="dxa"/><w:tblLayout w:type="fixed"/><w:tblBorders>${['top','left','bottom','right','insideH','insideV'].map(k=>`<w:${k} w:val="single" w:sz="4" w:color="C4D2DC"/>`).join('')}</w:tblBorders><w:tblCellMar><w:top w:w="${twip(op.pad)}" w:type="dxa"/><w:left w:w="${twip(op.pad)}" w:type="dxa"/><w:bottom w:w="${twip(op.pad)}" w:type="dxa"/><w:right w:w="${twip(op.pad)}" w:type="dxa"/></w:tblCellMar></w:tblPr><w:tblGrid>${op.colWidths.map(w=>`<w:gridCol w:w="${twip(w)}"/>`).join('')}</w:tblGrid>`;
        for(let ri=0;ri<op.rows.length;ri++){
          const row=op.rows[ri];body+=`<w:tr><w:trPr><w:cantSplit/>${row.head?'<w:tblHeader/>':''}</w:trPr>`;
          row.cells.forEach((lines,ci)=>{body+=`<w:tc><w:tcPr><w:tcW w:w="${twip(op.colWidths[ci])}" w:type="dxa"/><w:shd w:fill="${row.head?'163F59':ri%2===0?'F0F5F8':'FFFFFF'}"/></w:tcPr>${para(lines,op.size,op.leading,{bold:row.head,color:row.head?'#FFFFFF':'#111111'})}</w:tc>`;});
          body+='</w:tr>';
        }
        body+='</w:tbl>'+para([''],1,op.after);
      }
      if(op.kind==='image'){
        const rid='rImg'+(++n),file='figure'+n+path.extname(op.path);rels.push([rid,'image','media/'+file]);media['word/media/'+file]=fs.readFileSync(path.join(ROOT,op.path));
        const cx=Math.round(op.width*12700),cy=Math.round(op.height*12700);
        body+=`<w:p><w:pPr><w:jc w:val="center"/><w:spacing w:after="${twip(op.after)}" w:line="240" w:lineRule="auto"/></w:pPr><w:r><w:drawing><wp:inline distT="0" distB="0" distL="0" distR="0"><wp:extent cx="${cx}" cy="${cy}"/><wp:docPr id="${n}" name="${esc(op.alt || 'Sơ đồ cơ sở dữ liệu')}"/><a:graphic xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"><a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture"><pic:pic xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture"><pic:nvPicPr><pic:cNvPr id="0" name="${file}"/><pic:cNvPicPr/></pic:nvPicPr><pic:blipFill><a:blip r:embed="${rid}"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill><pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="${cx}" cy="${cy}"/></a:xfrm><a:prstGeom prst="rect"><a:avLst/></a:prstGeom></pic:spPr></pic:pic></a:graphicData></a:graphic></wp:inline></w:drawing></w:r></w:p>`;
      }
      first=false;
    }
  }
  body+=`<w:sectPr><w:headerReference w:type="default" r:id="rHeader"/><w:footerReference w:type="default" r:id="rFooter"/>${data[0].chapter==='cover'?'<w:titlePg/>':''}<w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="${twip(TOP)}" w:right="${twip(R)}" w:bottom="${twip(BOTTOM)}" w:left="${twip(L)}" w:header="500" w:footer="500"/></w:sectPr>`;
  if(data[0].chapter==='cover'){
    const borders=`<w:pgBorders w:offsetFrom="page" w:display="firstPage">${['top','left','bottom','right'].map(k=>`<w:${k} w:val="double" w:sz="8" w:space="24" w:color="111111"/>`).join('')}</w:pgBorders>`;
    body=body.replace('</w:sectPr>',borders+'</w:sectPr>');
  }
  const files={
    '[Content_Types].xml':`<?xml version="1.0" encoding="UTF-8"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Default Extension="png" ContentType="image/png"/>${[['/word/document.xml','document'],['/word/styles.xml','styles'],['/word/header1.xml','header'],['/word/footer1.xml','footer']].map(([part,type])=>`<Override PartName="${part}" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.${type}.main+xml"/>`).join('').replace('wordprocessingml.styles.main+xml','wordprocessingml.styles+xml').replace('wordprocessingml.header.main+xml','wordprocessingml.header+xml').replace('wordprocessingml.footer.main+xml','wordprocessingml.footer+xml')}</Types>`,
    '_rels/.rels':`<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rMain" Type="${RNS}/officeDocument" Target="word/document.xml"/></Relationships>`,
    'word/_rels/document.xml.rels':`<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">${rels.map(([id,type,target,mode])=>`<Relationship Id="${id}" Type="${RNS}/${type}" Target="${esc(target)}"${mode?' TargetMode="External"':''}/>`).join('')}</Relationships>`,
    'word/document.xml':`<?xml version="1.0" encoding="UTF-8"?><w:document xmlns:w="${W}" xmlns:r="${RNS}" xmlns:wp="http://schemas.openxmlformats.org/drawingml/2006/wordprocessingDrawing"><w:body>${body}</w:body></w:document>`,
    'word/styles.xml':`<w:styles xmlns:w="${W}"><w:docDefaults><w:rPrDefault><w:rPr><w:rFonts w:ascii="Times New Roman" w:hAnsi="Times New Roman"/><w:sz w:val="26"/><w:lang w:val="vi-VN"/></w:rPr></w:rPrDefault><w:pPrDefault><w:pPr><w:spacing w:after="0"/></w:pPr></w:pPrDefault></w:docDefaults><w:style w:type="paragraph" w:default="1" w:styleId="Normal"><w:name w:val="Normal"/></w:style><w:style w:type="paragraph" w:styleId="Heading1"><w:name w:val="heading 1"/><w:basedOn w:val="Normal"/><w:pPr><w:outlineLvl w:val="0"/></w:pPr></w:style></w:styles>`,
    'word/header1.xml':`<w:hdr xmlns:w="${W}">${para(['ORACLE  |  QUẢN LÝ NHÀ HÀNG HẢI SẢN'],8.3,12,{color:gray})}</w:hdr>`,
    'word/footer1.xml':`<w:ftr xmlns:w="${W}"><w:p><w:pPr><w:tabs><w:tab w:val="right" w:pos="${twip(WIDTH)}"/></w:tabs></w:pPr>${runs(['Nhóm 21'],'Times New Roman',9,gray)}<w:r><w:tab/></w:r><w:fldSimple w:instr="PAGE">${runs(['1'],'Times New Roman',9,gray)}</w:fldSimple></w:p></w:ftr>`,
    ...media
  };
  files['[Content_Types].xml']=files['[Content_Types].xml'].replace('<Default Extension="png" ContentType="image/png"/>','<Default Extension="png" ContentType="image/png"/><Default Extension="jpeg" ContentType="image/jpeg"/><Default Extension="jpg" ContentType="image/jpeg"/>');
  fs.writeFileSync(path.join(ROOT,name+'.docx'),zip(files));
}
async function main(){
  fs.mkdirSync(path.join(ROOT,'so_do'),{recursive:true});
  const imagePath=path.join(ROOT,'so_do/erd_15_bang.png');
  if(!fs.existsSync(imagePath))throw new Error('Missing diagram: '+imagePath);
  const logs=[];
  for(const [data,name]of [[report,'BaoCao_Oracle_Nhom21'],[oral,'ThuyetTrinh_Oracle_Nhom21']]){
    const layouts=await pdf(data,name);docx(data,layouts,name);
    logs.push({name,pages:data.length,layout:layouts.map((x,i)=>({page:i+1,title:data[i].title,bottomPt:Number(x.bottom.toFixed(1)),scale:x.scale}))});
  }
  fs.writeFileSync(path.join(__dirname,'kiem_tra_bo_cuc.json'),JSON.stringify(logs,null,2));
  console.log(JSON.stringify(logs.map(x=>({name:x.name,pages:x.pages,minBottom:Math.min(...x.layout.map(y=>y.bottomPt))})),null,2));
}
main().catch(e=>{console.error(e);process.exitCode=1;});
