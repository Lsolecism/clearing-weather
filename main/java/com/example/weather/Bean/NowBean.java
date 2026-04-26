package com.example.weather.Bean;

import java.io.Serializable;
import java.util.List;

public class NowBean implements Serializable {

    /**
     * cityid : 101110101
     * date : 2024-01-14
     * week : 星期日
     * update_time : 21:21
     * city : 西安
     * cityEn : xian
     * country : 中国
     * countryEn : China
     * wea : 多云
     * wea_img : yun
     * tem : 9.1
     * tem1 : 12
     * tem2 : 0
     * win : 东风
     * win_speed : 1级
     * win_meter : 1km/h
     * humidity : 42%
     * visibility : 10km
     * pressure : 981
     * air : 84
     * air_pm25 : 84
     * air_level : 良
     * air_tips : 各类人群可多参加户外活动，多呼吸一下清新的空气。
     * alarm : {"alarm_type":"暴雪","alarm_level":"蓝色","alarm_title":"陕西省发布暴雪蓝色预警","alarm_content":"陕西省气象台2024年01月14日17时00分发布暴雪蓝色预警：预计1月14日20时至15日20时，陕北中南部有小到中雪（2～5毫米），关中、商洛雨夹雪转小到中雪（1～5毫米），其中商洛部分、渭南东部部分地方、秦岭山区东段有大雪（5～8毫米），局地暴雪（10毫米以上）；汉中、安康小到中雨或雨夹雪（3～10毫米）；秦岭山区东段和巴山局地有冻雨。主要降水时段在15日白天。积雪深度：陕北中南部、关中中西部1～3厘米，关中东部、商洛、秦岭山区3～6厘米，秦岭山区东段局地8～10厘米。受雨雪、冻雨天气影响，陕北中南部、关中、商洛、秦巴山区将出现道路结冰，交通、铁路、航空、电力、通讯、设施农业将受到影响。另外，受冷空气影响，全省大部日平均气温下降5～8℃，局地8-10℃。（预警信息来源：国家预警信息发布中心）"}
     * rain_pcpn : 0
     * uvIndex : 0
     * uvDescription : 低
     * wea_day : 多云
     * wea_day_img : yun
     * wea_night : 多云
     * wea_night_img : yun
     * sunrise : 07:50
     * sunset : 17:55
     * hours : [{"hours":"20:00","wea":"晴","wea_img":"qing","tem":"8","win":"东北风","win_speed":"2级","vis":"43.96","aqinum":"87","aqi":"良"},{"hours":"21:00","wea":"晴","wea_img":"qing","tem":"7","win":"东北风","win_speed":"2级","vis":"43.96","aqinum":"55","aqi":"良"},{"hours":"22:00","wea":"晴","wea_img":"qing","tem":"6","win":"东北风","win_speed":"2级","vis":"43.96","aqinum":"55","aqi":"良"},{"hours":"23:00","wea":"晴","wea_img":"qing","tem":"5","win":"东北风","win_speed":"2级","vis":"43.96","aqinum":"56","aqi":"良"},{"hours":"00:00","wea":"晴","wea_img":"qing","tem":"5","win":"东北风","win_speed":"2级","vis":"39.96","aqinum":"57","aqi":"良"},{"hours":"01:00","wea":"晴","wea_img":"qing","tem":"4","win":"东北风","win_speed":"2级","vis":"33.81","aqinum":"60","aqi":"良"},{"hours":"02:00","wea":"多云","wea_img":"yun","tem":"4","win":"东北风","win_speed":"2级","vis":"29.3","aqinum":"62","aqi":"良"},{"hours":"03:00","wea":"雾","wea_img":"wu","tem":"3","win":"东北风","win_speed":"2级","vis":"31.4","aqinum":"61","aqi":"良"},{"hours":"04:00","wea":"阴","wea_img":"yin","tem":"3","win":"东北风","win_speed":"2级","vis":"33.81","aqinum":"60","aqi":"良"},{"hours":"05:00","wea":"多云","wea_img":"yun","tem":"3","win":"北东北风","win_speed":"2级","vis":"36.63","aqinum":"58","aqi":"良"},{"hours":"06:00","wea":"雾","wea_img":"wu","tem":"3","win":"东北风","win_speed":"2级","vis":"43.96","aqinum":"56","aqi":"良"},{"hours":"07:00","wea":"雾","wea_img":"wu","tem":"2","win":"东北风","win_speed":"2级","vis":"43.96","aqinum":"55","aqi":"良"},{"hours":"08:00","wea":"雾","wea_img":"wu","tem":"2","win":"东北风","win_speed":"2级","vis":"43.96","aqinum":"53","aqi":"良"},{"hours":"09:00","wea":"雾","wea_img":"wu","tem":"3","win":"东北风","win_speed":"2级","vis":"43.96","aqinum":"52","aqi":"良"},{"hours":"10:00","wea":"小雨","wea_img":"yu","tem":"3","win":"东北风","win_speed":"2级","vis":"43.96","aqinum":"51","aqi":"良"},{"hours":"11:00","wea":"雾","wea_img":"wu","tem":"4","win":"北东北风","win_speed":"2级","vis":"43.96","aqinum":"50","aqi":"优"},{"hours":"12:00","wea":"雾","wea_img":"wu","tem":"5","win":"北东北风","win_speed":"2级","vis":"43.96","aqinum":"48","aqi":"优"},{"hours":"13:00","wea":"雾","wea_img":"wu","tem":"5","win":"北东北风","win_speed":"1级","vis":"43.96","aqinum":"47","aqi":"优"},{"hours":"14:00","wea":"雾","wea_img":"wu","tem":"4","win":"北东北风","win_speed":"1级","vis":"43.96","aqinum":"47","aqi":"优"},{"hours":"15:00","wea":"雾","wea_img":"wu","tem":"3","win":"东北风","win_speed":"2级","vis":"27.97","aqinum":"45","aqi":"优"},{"hours":"16:00","wea":"小雪","wea_img":"xue","tem":"2","win":"北东北风","win_speed":"2级","vis":"19.62","aqinum":"44","aqi":"优"},{"hours":"17:00","wea":"多云","wea_img":"yun","tem":"2","win":"东北风","win_speed":"2级","vis":"16.08","aqinum":"44","aqi":"优"},{"hours":"18:00","wea":"阴","wea_img":"yin","tem":"2","win":"东北风","win_speed":"2级","vis":"16","aqinum":"42","aqi":"优"},{"hours":"19:00","wea":"阴","wea_img":"yin","tem":"2","win":"东北风","win_speed":"2级","vis":"14.88","aqinum":"41","aqi":"优"},{"hours":"20:00","wea":"阴","wea_img":"yin","tem":"1","win":"东北风","win_speed":"2级","vis":"13.95","aqinum":"41","aqi":"优"},{"hours":"21:00","wea":"阴","wea_img":"yin","tem":"1","win":"东北风","win_speed":"2级","vis":"14.16","aqinum":"40","aqi":"优"},{"hours":"22:00","wea":"阴","wea_img":"yin","tem":"1","win":"北东北风","win_speed":"2级","vis":"13.44","aqinum":"38","aqi":"优"},{"hours":"23:00","wea":"阴","wea_img":"yin","tem":"1","win":"北东北风","win_speed":"2级","vis":"12.96","aqinum":"38","aqi":"优"}]
     * aqi : {"update_time":"20:38","air":"87","air_level":"良","air_tips":"各类人群可多参加户外活动，多呼吸一下清新的空气。","pm25":"40","pm25_desc":"良","pm10":"123","pm10_desc":"轻度污染","o3":"50","o3_desc":"","no2":"48","no2_desc":"","so2":"7","so2_desc":"","co":"0.5","co_desc":"","kouzhao":"不用佩戴口罩","yundong":"适宜运动","waichu":"适宜外出","kaichuang":"适宜开窗","jinghuaqi":"不需要打开"}
     * zhishu : {"chuanyi":{"level":"寒冷","tips":"建议着厚羽绒服等隆冬服装。"},"daisan":{"level":"不带伞","tips":"天气较好，不用带雨伞。"},"ganmao":{"level":"极易发","tips":"强降温，天气寒冷，极易发生感冒。"},"chenlian":{"level":"适宜","tips":"天气不错，空气清新。"},"ziwaixian":{"level":"弱","tips":"辐射较弱，涂擦SPF12-15、PA+护肤品。"},"liangshai":{"level":"基本适宜","tips":"天气不错，抓紧时机让衣物晒太阳吧。"},"kaiche":{"level":"","tips":""},"xiche":{"level":"较适宜","tips":"无雨且风力较小，易保持清洁度。"},"lvyou":{"level":"较适宜","tips":"有微风稍冷，但仍可尽情享受自然。"},"diaoyu":{"level":"较适宜","tips":"风稍大会对垂钓产生一定影响。"}}
     */

    private String cityid;
    private String date;
    private String week;
    private String update_time;
    private String city;
    private String cityEn;
    private String country;
    private String countryEn;
    private String wea;
    private String wea_img;
    private String tem;
    private String tem1;
    private String tem2;
    private String win;
    private String win_speed;
    private String win_meter;
    private String humidity;
    private String visibility;
    private String pressure;
    private String air;
    private String air_pm25;
    private String air_level;
    private String air_tips;
    private AlarmBean alarm;
    private String rain_pcpn;
    private String uvIndex;
    private String uvDescription;
    private String wea_day;
    private String wea_day_img;
    private String wea_night;
    private String wea_night_img;
    private String sunrise;
    private String sunset;
    private AqiBean aqi;
    private ZhishuBean zhishu;
    private List<HoursBean> hours;

    public String getCityid() {
        return cityid;
    }

    public void setCityid(String cityid) {
        this.cityid = cityid;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getWeek() {
        return week;
    }

    public void setWeek(String week) {
        this.week = week;
    }

    public String getUpdate_time() {
        return update_time;
    }

    public void setUpdate_time(String update_time) {
        this.update_time = update_time;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCityEn() {
        return cityEn;
    }

    public void setCityEn(String cityEn) {
        this.cityEn = cityEn;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCountryEn() {
        return countryEn;
    }

    public void setCountryEn(String countryEn) {
        this.countryEn = countryEn;
    }

    public String getWea() {
        return wea;
    }

    public void setWea(String wea) {
        this.wea = wea;
    }

    public String getWea_img() {
        return wea_img;
    }

    public void setWea_img(String wea_img) {
        this.wea_img = wea_img;
    }

    public String getTem() {
        return tem;
    }

    public void setTem(String tem) {
        this.tem = tem;
    }

    public String getTem1() {
        return tem1;
    }

    public void setTem1(String tem1) {
        this.tem1 = tem1;
    }

    public String getTem2() {
        return tem2;
    }

    public void setTem2(String tem2) {
        this.tem2 = tem2;
    }

    public String getWin() {
        return win;
    }

    public void setWin(String win) {
        this.win = win;
    }

    public String getWin_speed() {
        return win_speed;
    }

    public void setWin_speed(String win_speed) {
        this.win_speed = win_speed;
    }

    public String getWin_meter() {
        return win_meter;
    }

    public void setWin_meter(String win_meter) {
        this.win_meter = win_meter;
    }

    public String getHumidity() {
        return humidity;
    }

    public void setHumidity(String humidity) {
        this.humidity = humidity;
    }

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }

    public String getPressure() {
        return pressure;
    }

    public void setPressure(String pressure) {
        this.pressure = pressure;
    }

    public String getAir() {
        return air;
    }

    public void setAir(String air) {
        this.air = air;
    }

    public String getAir_pm25() {
        return air_pm25;
    }

    public void setAir_pm25(String air_pm25) {
        this.air_pm25 = air_pm25;
    }

    public String getAir_level() {
        return air_level;
    }

    public void setAir_level(String air_level) {
        this.air_level = air_level;
    }

    public String getAir_tips() {
        return air_tips;
    }

    public void setAir_tips(String air_tips) {
        this.air_tips = air_tips;
    }

    public AlarmBean getAlarm() {
        return alarm;
    }

    public void setAlarm(AlarmBean alarm) {
        this.alarm = alarm;
    }

    public String getRain_pcpn() {
        return rain_pcpn;
    }

    public void setRain_pcpn(String rain_pcpn) {
        this.rain_pcpn = rain_pcpn;
    }

    public String getUvIndex() {
        return uvIndex;
    }

    public void setUvIndex(String uvIndex) {
        this.uvIndex = uvIndex;
    }

    public String getUvDescription() {
        return uvDescription;
    }

    public void setUvDescription(String uvDescription) {
        this.uvDescription = uvDescription;
    }

    public String getWea_day() {
        return wea_day;
    }

    public void setWea_day(String wea_day) {
        this.wea_day = wea_day;
    }

    public String getWea_day_img() {
        return wea_day_img;
    }

    public void setWea_day_img(String wea_day_img) {
        this.wea_day_img = wea_day_img;
    }

    public String getWea_night() {
        return wea_night;
    }

    public void setWea_night(String wea_night) {
        this.wea_night = wea_night;
    }

    public String getWea_night_img() {
        return wea_night_img;
    }

    public void setWea_night_img(String wea_night_img) {
        this.wea_night_img = wea_night_img;
    }

    public String getSunrise() {
        return sunrise;
    }

    public void setSunrise(String sunrise) {
        this.sunrise = sunrise;
    }

    public String getSunset() {
        return sunset;
    }

    public void setSunset(String sunset) {
        this.sunset = sunset;
    }

    public AqiBean getAqi() {
        return aqi;
    }

    public void setAqi(AqiBean aqi) {
        this.aqi = aqi;
    }

    public ZhishuBean getZhishu() {
        return zhishu;
    }

    public void setZhishu(ZhishuBean zhishu) {
        this.zhishu = zhishu;
    }

    public List<HoursBean> getHours() {
        return hours;
    }

    public void setHours(List<HoursBean> hours) {
        this.hours = hours;
    }

    public static class AlarmBean {
        /**
         * alarm_type : 暴雪
         * alarm_level : 蓝色
         * alarm_title : 陕西省发布暴雪蓝色预警
         * alarm_content : 陕西省气象台2024年01月14日17时00分发布暴雪蓝色预警：预计1月14日20时至15日20时，陕北中南部有小到中雪（2～5毫米），关中、商洛雨夹雪转小到中雪（1～5毫米），其中商洛部分、渭南东部部分地方、秦岭山区东段有大雪（5～8毫米），局地暴雪（10毫米以上）；汉中、安康小到中雨或雨夹雪（3～10毫米）；秦岭山区东段和巴山局地有冻雨。主要降水时段在15日白天。积雪深度：陕北中南部、关中中西部1～3厘米，关中东部、商洛、秦岭山区3～6厘米，秦岭山区东段局地8～10厘米。受雨雪、冻雨天气影响，陕北中南部、关中、商洛、秦巴山区将出现道路结冰，交通、铁路、航空、电力、通讯、设施农业将受到影响。另外，受冷空气影响，全省大部日平均气温下降5～8℃，局地8-10℃。（预警信息来源：国家预警信息发布中心）
         */

        private String alarm_type;
        private String alarm_level;
        private String alarm_title;
        private String alarm_content;

        public String getAlarm_type() {
            return alarm_type;
        }

        public void setAlarm_type(String alarm_type) {
            this.alarm_type = alarm_type;
        }

        public String getAlarm_level() {
            return alarm_level;
        }

        public void setAlarm_level(String alarm_level) {
            this.alarm_level = alarm_level;
        }

        public String getAlarm_title() {
            return alarm_title;
        }

        public void setAlarm_title(String alarm_title) {
            this.alarm_title = alarm_title;
        }

        public String getAlarm_content() {
            return alarm_content;
        }

        public void setAlarm_content(String alarm_content) {
            this.alarm_content = alarm_content;
        }
    }

    public static class AqiBean {
        /**
         * update_time : 20:38
         * air : 87
         * air_level : 良
         * air_tips : 各类人群可多参加户外活动，多呼吸一下清新的空气。
         * pm25 : 40
         * pm25_desc : 良
         * pm10 : 123
         * pm10_desc : 轻度污染
         * o3 : 50
         * o3_desc :
         * no2 : 48
         * no2_desc :
         * so2 : 7
         * so2_desc :
         * co : 0.5
         * co_desc :
         * kouzhao : 不用佩戴口罩
         * yundong : 适宜运动
         * waichu : 适宜外出
         * kaichuang : 适宜开窗
         * jinghuaqi : 不需要打开
         */

        private String update_time;
        private String air;
        private String air_level;
        private String air_tips;
        private String pm25;
        private String pm25_desc;
        private String pm10;
        private String pm10_desc;
        private String o3;
        private String o3_desc;
        private String no2;
        private String no2_desc;
        private String so2;
        private String so2_desc;
        private String co;
        private String co_desc;
        private String kouzhao;
        private String yundong;
        private String waichu;
        private String kaichuang;
        private String jinghuaqi;

        public String getUpdate_time() {
            return update_time;
        }

        public void setUpdate_time(String update_time) {
            this.update_time = update_time;
        }

        public String getAir() {
            return air;
        }

        public void setAir(String air) {
            this.air = air;
        }

        public String getAir_level() {
            return air_level;
        }

        public void setAir_level(String air_level) {
            this.air_level = air_level;
        }

        public String getAir_tips() {
            return air_tips;
        }

        public void setAir_tips(String air_tips) {
            this.air_tips = air_tips;
        }

        public String getPm25() {
            return pm25;
        }

        public void setPm25(String pm25) {
            this.pm25 = pm25;
        }

        public String getPm25_desc() {
            return pm25_desc;
        }

        public void setPm25_desc(String pm25_desc) {
            this.pm25_desc = pm25_desc;
        }

        public String getPm10() {
            return pm10;
        }

        public void setPm10(String pm10) {
            this.pm10 = pm10;
        }

        public String getPm10_desc() {
            return pm10_desc;
        }

        public void setPm10_desc(String pm10_desc) {
            this.pm10_desc = pm10_desc;
        }

        public String getO3() {
            return o3;
        }

        public void setO3(String o3) {
            this.o3 = o3;
        }

        public String getO3_desc() {
            return o3_desc;
        }

        public void setO3_desc(String o3_desc) {
            this.o3_desc = o3_desc;
        }

        public String getNo2() {
            return no2;
        }

        public void setNo2(String no2) {
            this.no2 = no2;
        }

        public String getNo2_desc() {
            return no2_desc;
        }

        public void setNo2_desc(String no2_desc) {
            this.no2_desc = no2_desc;
        }

        public String getSo2() {
            return so2;
        }

        public void setSo2(String so2) {
            this.so2 = so2;
        }

        public String getSo2_desc() {
            return so2_desc;
        }

        public void setSo2_desc(String so2_desc) {
            this.so2_desc = so2_desc;
        }

        public String getCo() {
            return co;
        }

        public void setCo(String co) {
            this.co = co;
        }

        public String getCo_desc() {
            return co_desc;
        }

        public void setCo_desc(String co_desc) {
            this.co_desc = co_desc;
        }

        public String getKouzhao() {
            return kouzhao;
        }

        public void setKouzhao(String kouzhao) {
            this.kouzhao = kouzhao;
        }

        public String getYundong() {
            return yundong;
        }

        public void setYundong(String yundong) {
            this.yundong = yundong;
        }

        public String getWaichu() {
            return waichu;
        }

        public void setWaichu(String waichu) {
            this.waichu = waichu;
        }

        public String getKaichuang() {
            return kaichuang;
        }

        public void setKaichuang(String kaichuang) {
            this.kaichuang = kaichuang;
        }

        public String getJinghuaqi() {
            return jinghuaqi;
        }

        public void setJinghuaqi(String jinghuaqi) {
            this.jinghuaqi = jinghuaqi;
        }
    }

    public static class ZhishuBean {
        /**
         * chuanyi : {"level":"寒冷","tips":"建议着厚羽绒服等隆冬服装。"}
         * daisan : {"level":"不带伞","tips":"天气较好，不用带雨伞。"}
         * ganmao : {"level":"极易发","tips":"强降温，天气寒冷，极易发生感冒。"}
         * chenlian : {"level":"适宜","tips":"天气不错，空气清新。"}
         * ziwaixian : {"level":"弱","tips":"辐射较弱，涂擦SPF12-15、PA+护肤品。"}
         * liangshai : {"level":"基本适宜","tips":"天气不错，抓紧时机让衣物晒太阳吧。"}
         * kaiche : {"level":"","tips":""}
         * xiche : {"level":"较适宜","tips":"无雨且风力较小，易保持清洁度。"}
         * lvyou : {"level":"较适宜","tips":"有微风稍冷，但仍可尽情享受自然。"}
         * diaoyu : {"level":"较适宜","tips":"风稍大会对垂钓产生一定影响。"}
         */

        private ChuanyiBean chuanyi;
        private DaisanBean daisan;
        private GanmaoBean ganmao;
        private ChenlianBean chenlian;
        private ZiwaixianBean ziwaixian;
        private LiangshaiBean liangshai;
        private KaicheBean kaiche;
        private XicheBean xiche;
        private LvyouBean lvyou;
        private DiaoyuBean diaoyu;

        public ChuanyiBean getChuanyi() {
            return chuanyi;
        }

        public void setChuanyi(ChuanyiBean chuanyi) {
            this.chuanyi = chuanyi;
        }

        public DaisanBean getDaisan() {
            return daisan;
        }

        public void setDaisan(DaisanBean daisan) {
            this.daisan = daisan;
        }

        public GanmaoBean getGanmao() {
            return ganmao;
        }

        public void setGanmao(GanmaoBean ganmao) {
            this.ganmao = ganmao;
        }

        public ChenlianBean getChenlian() {
            return chenlian;
        }

        public void setChenlian(ChenlianBean chenlian) {
            this.chenlian = chenlian;
        }

        public ZiwaixianBean getZiwaixian() {
            return ziwaixian;
        }

        public void setZiwaixian(ZiwaixianBean ziwaixian) {
            this.ziwaixian = ziwaixian;
        }

        public LiangshaiBean getLiangshai() {
            return liangshai;
        }

        public void setLiangshai(LiangshaiBean liangshai) {
            this.liangshai = liangshai;
        }

        public KaicheBean getKaiche() {
            return kaiche;
        }

        public void setKaiche(KaicheBean kaiche) {
            this.kaiche = kaiche;
        }

        public XicheBean getXiche() {
            return xiche;
        }

        public void setXiche(XicheBean xiche) {
            this.xiche = xiche;
        }

        public LvyouBean getLvyou() {
            return lvyou;
        }

        public void setLvyou(LvyouBean lvyou) {
            this.lvyou = lvyou;
        }

        public DiaoyuBean getDiaoyu() {
            return diaoyu;
        }

        public void setDiaoyu(DiaoyuBean diaoyu) {
            this.diaoyu = diaoyu;
        }

        public static class ChuanyiBean {
            /**
             * level : 寒冷
             * tips : 建议着厚羽绒服等隆冬服装。
             */

            private String level;
            private String tips;

            public String getLevel() {
                return level;
            }

            public void setLevel(String level) {
                this.level = level;
            }

            public String getTips() {
                return tips;
            }

            public void setTips(String tips) {
                this.tips = tips;
            }
        }

        public static class DaisanBean {
            /**
             * level : 不带伞
             * tips : 天气较好，不用带雨伞。
             */

            private String level;
            private String tips;

            public String getLevel() {
                return level;
            }

            public void setLevel(String level) {
                this.level = level;
            }

            public String getTips() {
                return tips;
            }

            public void setTips(String tips) {
                this.tips = tips;
            }
        }

        public static class GanmaoBean {
            /**
             * level : 极易发
             * tips : 强降温，天气寒冷，极易发生感冒。
             */

            private String level;
            private String tips;

            public String getLevel() {
                return level;
            }

            public void setLevel(String level) {
                this.level = level;
            }

            public String getTips() {
                return tips;
            }

            public void setTips(String tips) {
                this.tips = tips;
            }
        }

        public static class ChenlianBean {
            /**
             * level : 适宜
             * tips : 天气不错，空气清新。
             */

            private String level;
            private String tips;

            public String getLevel() {
                return level;
            }

            public void setLevel(String level) {
                this.level = level;
            }

            public String getTips() {
                return tips;
            }

            public void setTips(String tips) {
                this.tips = tips;
            }
        }

        public static class ZiwaixianBean {
            /**
             * level : 弱
             * tips : 辐射较弱，涂擦SPF12-15、PA+护肤品。
             */

            private String level;
            private String tips;

            public String getLevel() {
                return level;
            }

            public void setLevel(String level) {
                this.level = level;
            }

            public String getTips() {
                return tips;
            }

            public void setTips(String tips) {
                this.tips = tips;
            }
        }

        public static class LiangshaiBean {
            /**
             * level : 基本适宜
             * tips : 天气不错，抓紧时机让衣物晒太阳吧。
             */

            private String level;
            private String tips;

            public String getLevel() {
                return level;
            }

            public void setLevel(String level) {
                this.level = level;
            }

            public String getTips() {
                return tips;
            }

            public void setTips(String tips) {
                this.tips = tips;
            }
        }

        public static class KaicheBean {
            /**
             * level :
             * tips :
             */

            private String level;
            private String tips;

            public String getLevel() {
                return level;
            }

            public void setLevel(String level) {
                this.level = level;
            }

            public String getTips() {
                return tips;
            }

            public void setTips(String tips) {
                this.tips = tips;
            }
        }

        public static class XicheBean {
            /**
             * level : 较适宜
             * tips : 无雨且风力较小，易保持清洁度。
             */

            private String level;
            private String tips;

            public String getLevel() {
                return level;
            }

            public void setLevel(String level) {
                this.level = level;
            }

            public String getTips() {
                return tips;
            }

            public void setTips(String tips) {
                this.tips = tips;
            }
        }

        public static class LvyouBean {
            /**
             * level : 较适宜
             * tips : 有微风稍冷，但仍可尽情享受自然。
             */

            private String level;
            private String tips;

            public String getLevel() {
                return level;
            }

            public void setLevel(String level) {
                this.level = level;
            }

            public String getTips() {
                return tips;
            }

            public void setTips(String tips) {
                this.tips = tips;
            }
        }

        public static class DiaoyuBean {
            /**
             * level : 较适宜
             * tips : 风稍大会对垂钓产生一定影响。
             */

            private String level;
            private String tips;

            public String getLevel() {
                return level;
            }

            public void setLevel(String level) {
                this.level = level;
            }

            public String getTips() {
                return tips;
            }

            public void setTips(String tips) {
                this.tips = tips;
            }
        }
    }

    public static class HoursBean {
        /**
         * hours : 20:00
         * wea : 晴
         * wea_img : qing
         * tem : 8
         * win : 东北风
         * win_speed : 2级
         * vis : 43.96
         * aqinum : 87
         * aqi : 良
         */

        private String hours;
        private String wea;
        private String wea_img;
        private String tem;
        private String win;
        private String win_speed;
        private String vis;
        private String aqinum;
        private String aqi;

        public String getHours() {
            return hours;
        }

        public void setHours(String hours) {
            this.hours = hours;
        }

        public String getWea() {
            return wea;
        }

        public void setWea(String wea) {
            this.wea = wea;
        }

        public String getWea_img() {
            return wea_img;
        }

        public void setWea_img(String wea_img) {
            this.wea_img = wea_img;
        }

        public String getTem() {
            return tem;
        }

        public void setTem(String tem) {
            this.tem = tem;
        }

        public String getWin() {
            return win;
        }

        public void setWin(String win) {
            this.win = win;
        }

        public String getWin_speed() {
            return win_speed;
        }

        public void setWin_speed(String win_speed) {
            this.win_speed = win_speed;
        }

        public String getVis() {
            return vis;
        }

        public void setVis(String vis) {
            this.vis = vis;
        }

        public String getAqinum() {
            return aqinum;
        }

        public void setAqinum(String aqinum) {
            this.aqinum = aqinum;
        }

        public String getAqi() {
            return aqi;
        }

        public void setAqi(String aqi) {
            this.aqi = aqi;
        }
    }
}
